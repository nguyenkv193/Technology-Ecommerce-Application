# CHECKOUT — Đặt hàng từ giỏ hàng

**Trạng thái: bản đề xuất để duyệt, chưa chạy bộ ca dưới đây.** Branch `fixbug/checkout-module`. [Kế hoạch tổng thể](master-test-plan.md) · [API](api-inventory.md).

## Cách đọc và chuẩn bị

- P0 chặn phát hành nếu sai tiền, trừ tồn kho hai lần, cho đặt hàng ngừng bán/hết hàng, mất giỏ khi lỗi hoặc để lọt đơn không hợp lệ. P1 luồng chính và UX xác thực.
- Mặc định dùng tài khoản thử A (và B cho ca tranh chấp chiếc cuối), có giỏ hàng hợp lệ với biến thể `V1` (giá 10.000.000đ, stock=5, rewardPoints=100) và `V2` (giá 5.000.000đ, stock=1).
- API chính: `POST /api/v1/orders/checkout`.
- **K1–K4** là các phát hiện khi khảo sát mã nguồn và đề xuất nghiệp vụ cần duyệt trước khi chốt assertion đánh trượt.

## 1. Điều kiện đầu vào & Validation

Nguồn [OrderController](../backend/src/main/java/com/project/techstore/order/controller/OrderController.java), [CreateOrderFromCartRequest](../backend/src/main/java/com/project/techstore/order/dto/CreateOrderFromCartRequest.java), [OrderService](../backend/src/main/java/com/project/techstore/order/service/OrderService.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| CHK-01 | P0 | API | Khách chưa đăng nhập gọi `POST /api/v1/orders/checkout` | Trả 401, không tạo đơn hay trừ tồn kho |
| CHK-02 | P0 | API | User A có giỏ hàng trống (hoặc chưa có giỏ) gọi checkout | Trả 400/404, không tạo đơn hàng |
| CHK-03 | P0 | API + UI | Bỏ trống `recipientName`, `phoneNumber`, hoặc `shippingAddress` | UI chặn gửi; API độc lập trả 400 |
| CHK-04 | P1 | API + UI | Nhập SĐT sai định dạng (`123`, `0212345678`, `0\|12345678`) hoặc gửi `paymentMethod: null` (K2, K4) | Từ chối SĐT sai bằng 400; `paymentMethod: null` được chặn hoặc fallback an toàn về `COD` (không lỗi DB/500) |

## 2. Tồn kho, sản phẩm ngừng bán & tranh chấp

Nguồn [OrderService](../backend/src/main/java/com/project/techstore/order/service/OrderService.java), [ProductVariantRepository](../backend/src/main/java/com/project/techstore/product/repository/ProductVariantRepository.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| CHK-05 | P0 | API | Số lượng trong giỏ vượt tồn kho tại thời điểm checkout (`decrementStockIfAvailable == 0`) | Trả 400 `OUT_OF_STOCK`, rollback transaction, **giỏ hàng còn nguyên**, không tạo đơn hay trừ điểm |
| CHK-06 | P0 | API | A và B cùng mua chiếc cuối cùng (`stock = 1`) | Đúng 1 phiên tạo đơn 201 (`stock` về 0); phiên còn lại nhận 400 `OUT_OF_STOCK` và giữ nguyên giỏ |
| CHK-07 | P0 | API | Biến thể hoặc sản phẩm gốc chuyển sang `INACTIVE` sau khi đã nằm trong giỏ rồi mới bấm checkout (K1) | Từ chối checkout (400 `INVALID_REQUEST`), không trừ tồn kho, giữ nguyên giỏ hàng |

## 3. Tính tiền, điểm thưởng & snapshot đơn hàng

Nguồn [OrderService](../backend/src/main/java/com/project/techstore/order/service/OrderService.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| CHK-08 | P0 | API + UI | Checkout COD hợp lệ với `V1` (SL 2) | 201, tạo `Order` + snapshot `OrderItem` (giá, tên, SKU), trừ `stock` còn 3, tính đúng `totalAmount` & `finalAmount`, làm trống giỏ hàng |
| CHK-09 | P0 | API | Checkout có dùng điểm hợp lệ (vd: 1.000 điểm = 100.000đ) | Trừ số dư điểm user, tạo `PointTransaction` loại `REDEEM` (-1000), `discountAmount = 100000`, `finalAmount = totalAmount - 100000` |
| CHK-10 | P0 | API | Dùng điểm vượt số dư hoặc vượt trần `floor(totalAmount / 100)` | Trả 400 `INVALID_REQUEST`, không tạo đơn, không trừ điểm, rollback tồn kho và giữ nguyên giỏ |

## 4. Giao diện Checkout & chống bấm lặp

Nguồn [CartView](../frontend/src/views/CartView.vue).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| CHK-11 | P0 | UI | Mô phỏng API checkout chậm, nhấn nút "Xác nhận đặt hàng" hai lần liên tiếp (K3) | Nút bị khóa khi đang xử lý (`submitting`), chỉ gửi đúng **1 request** `POST /orders/checkout` |
| CHK-12 | P1 | UI | Checkout thành công ở `/cart` với COD | Hiện modal tóm tắt đơn hàng (mã đơn, người nhận, tổng tiền), giỏ hàng được làm trống |

## Quyết định nghiệp vụ đề xuất

| Mã | Điều quan sát được | Đề xuất để duyệt |
|---|---|---|
| K1 | `OrderService.createOrderFromCart` trừ tồn kho bằng `decrementStockIfAvailable` nhưng **chưa kiểm tra** `variant.getStatus()` và `product.getStatus()`. Nếu sản phẩm/biến thể bị Admin tắt (`INACTIVE`) sau khi user đã thêm vào giỏ, user **vẫn đặt được hàng**. | Bổ sung kiểm tra `ACTIVE` cho cả variant và product trước khi trừ tồn kho trong `createOrderFromCart`. |
| K2 | `CreateOrderFromCartRequest.phoneNumber` chỉ có `@NotBlank`, **không có `@Pattern`**; `CartView.vue` cũng chỉ kiểm tra rỗng nên chấp nhận cả `"123"` hay `"abc"`. | Đồng bộ regex `^(0|\+84)[35789][0-9]{8}$` ở cả `CreateOrderFromCartRequest` và `CartView.vue` (nhất quán với `AUTH`/`USER`). |
| K3 | Trong `CartView.vue`, hàm `handleCheckout` đặt `submitting.value = true` nhưng **chưa guard `if (submitting.value) return`** ở đầu hàm (phòng trường hợp Enter/submit programmatically lặp trước khi DOM kịp disable button). | Thêm `if (submitting.value) return` ngay đầu `handleCheckout`. |
| K4 | Khi client gửi JSON có `"paymentMethod": null` rõ ràng, Jackson ghi đè `@Builder.Default` thành `null` trên `CreateOrderFromCartRequest`. | Thêm `@NotNull` hoặc xử lý fallback `PaymentMethod method = request.getPaymentMethod() != null ? request.getPaymentMethod() : PaymentMethod.COD` trong `OrderService` để không lưu `payment_method = NULL`. |

## Thứ tự thực thi sau khi duyệt

1. Viết `backend/src/test/java/com/project/techstore/order/CheckoutFlowTest.java` (MockMvc qua Security, test `CHK-01..10`, gồm `K1`, `K2`, `K4`).
2. Viết `frontend/src/views/__tests__/CheckoutFlow.spec.ts` (test `K2`, `K3`, `CHK-12`).
3. Viết `e2e/tests/checkout-flows.spec.ts` (Playwright desktop + mobile).
4. Chạy baseline ghi vào `specs/checkout-results.md`, rồi fix từng bug P0 → P1.
