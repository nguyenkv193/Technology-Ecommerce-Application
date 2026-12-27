# ORDER — Quản lý đơn hàng & vòng đời trạng thái

**Trạng thái: bản đề xuất để duyệt, chưa chạy bộ ca dưới đây.** Branch `fixbug/order-module`. [Kế hoạch tổng thể](master-test-plan.md) · [API](api-inventory.md).

## Cách đọc và chuẩn bị

- P0 chặn phát hành nếu sai quyền truy cập, hoàn kho/điểm nhiều lần, mở lại đơn đã hủy, hoặc chuyển ngược trạng thái làm sai dữ liệu tài chính/tồn kho. P1 luồng chính và UX lọc/hiển thị.
- Dùng tài khoản thử User A, User B và Admin M. API nằm dưới `/api/v1/orders`.
- **O1–O4** là các phát hiện khi khảo sát mã nguồn và đề xuất nghiệp vụ cần duyệt trước khi chốt assertion đánh trượt.

## 1. Quyền truy cập & xem danh sách/chi tiết

Nguồn [OrderController](../backend/src/main/java/com/project/techstore/order/controller/OrderController.java), [OrderService](../backend/src/main/java/com/project/techstore/order/service/OrderService.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| ORD-01 | P0 | API | Khách chưa đăng nhập gọi `GET /orders`, `GET /orders/{id}`, `PUT /orders/{id}/cancel`, `PUT /orders/{id}/status`, `PUT /orders/{id}/confirm-payment` | Tất cả trả 401 |
| ORD-02 | P0 | API | User B xem hoặc hủy đơn của User A; User A gọi endpoint Admin (`PUT /status`, `PUT /confirm-payment`) | Tất cả trả 403 `ACCESS_DENIED` |
| ORD-03 | P1 | API | Admin xem danh sách tất cả đơn; User A lọc theo `status` và `keyword` | Admin thấy toàn bộ; User A chỉ thấy đơn của mình khớp bộ lọc |

## 2. Khách hàng hủy đơn hàng

Nguồn [OrderService](../backend/src/main/java/com/project/techstore/order/service/OrderService.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| ORD-04 | P0 | API | User A hủy đơn `PENDING` hoặc `CONFIRMED` (có dùng điểm) | 200, chuyển `CANCELLED`, hoàn kho đúng 1 lần, hoàn điểm đúng 1 lần; nếu đơn đã `PAID` thì chuyển `REFUNDED` |
| ORD-05 | P0 | API | User A hủy đơn đang ở trạng thái `SHIPPING`, `DELIVERED`, hoặc đã `CANCELLED` | Từ chối 400 `INVALID_REQUEST`, không hoàn kho hay đổi trạng thái |
| ORD-06 | P0 | API | User A gửi hủy lặp lại 2 lần cho cùng đơn | Lần 1 thành công và hoàn kho 1 lần; lần 2 bị chặn 400, tồn kho và điểm không đổi thêm |

## 3. Admin chuyển trạng thái đơn hàng

Nguồn [OrderService](../backend/src/main/java/com/project/techstore/order/service/OrderService.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| ORD-07 | P0 | API | Admin chuyển tuần tự `PENDING → CONFIRMED → SHIPPING → DELIVERED` | Tất cả trả 200, cập nhật đúng trạng thái và gửi thông báo |
| ORD-08 | P0 | API | Admin cập nhật `DELIVERED` kèm `paymentStatus = PAID` (lần đầu và lặp lại) (O4) | Cộng điểm thưởng (`EARN`) đúng 1 lần, set `paidAt != null` |
| ORD-09 | P0 | API | Admin thử mở lại đơn **`CANCELLED`** sang `CONFIRMED` (hoặc `PENDING`) rồi hủy lại (O1) | Từ chối 400 `INVALID_REQUEST` — `CANCELLED` là trạng thái cuối, **ngăn hoàn kho lần hai** |
| ORD-10 | P0 | API | Admin thử chuyển đơn **`DELIVERED`** sang `CANCELLED` hoặc quay ngược về `PENDING`/`CONFIRMED`/`SHIPPING` (O2) | Từ chối 400 `INVALID_REQUEST`; vẫn cho giữ nguyên `DELIVERED` để cập nhật `paymentStatus = PAID` |
| ORD-11 | P1 | API | Admin chuyển đơn đang `PAID` sang `CANCELLED` mà không truyền `paymentStatus` (O3) | Tự động chuyển `paymentStatus` từ `PAID` sang `REFUNDED` (đồng bộ với `cancelOrder`) |

## 4. Giao diện danh sách & lọc đơn hàng

Nguồn [OrdersView](../frontend/src/views/OrdersView.vue).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| ORD-12 | P1 | UI | User mở `/orders`, lọc theo tab trạng thái và từ khóa, kiểm tra hiển thị trạng thái | Tải lại danh sách đúng theo bộ lọc; chỉ hiện đúng thông tin đơn của user |

## Quyết định nghiệp vụ đề xuất

| Mã | Điều quan sát được | Đề xuất để duyệt |
|---|---|---|
| O1 | `OrderService.updateOrderStatus` **gán thẳng `newStatus` không kiểm tra state transition** → Admin có thể mở lại đơn `CANCELLED` sang `CONFIRMED` rồi chuyển `CANCELLED` lần nữa, khiến `restoreOrderStock(order)` chạy **2 lần** (sai lệch tồn kho nghiêm trọng). | Coi `CANCELLED` là trạng thái cuối (chỉ cho phép giữ nguyên `CANCELLED` nếu cần cập nhật `paymentStatus`, chặn mọi chuyển sang trạng thái khác bằng 400). |
| O2 | Tương tự `O1`, Admin có thể chuyển đơn `DELIVERED` sang `CANCELLED` (hoàn kho đơn đã giao thành công) hoặc lùi trạng thái về `PENDING`/`CONFIRMED`/`SHIPPING`. | Cấm chuyển từ `DELIVERED` sang bất kỳ trạng thái nào khác (chỉ cho giữ `DELIVERED` để cập nhật `paymentStatus`). Đồng thời cấm chuyển lùi (`CONFIRMED → PENDING`, `SHIPPING → PENDING/CONFIRMED`). |
| O3 | Khi Admin hủy đơn đang `PAID` qua `updateOrderStatus` mà không gửi `paymentStatus`, đơn vẫn giữ `paymentStatus = PAID` dù đã `CANCELLED` (lệch với `cancelOrder` vốn tự chuyển sang `REFUNDED`). | Tự động chuyển `PAID` → `REFUNDED` khi Admin chuyển đơn sang `CANCELLED` nếu `request.getPaymentStatus() == null`. |
| O4 | Khi Admin đặt `paymentStatus = PAID` trong `updateOrderStatus`, `order.paidAt` vẫn `null` (không được gán thời điểm thanh toán như `confirmPayment` và webhook). | Nếu `request.getPaymentStatus() == PaymentStatus.PAID && order.getPaidAt() == null`, set `order.setPaidAt(Instant.now())`. |

## Thứ tự thực thi sau khi duyệt

1. Viết `backend/src/test/java/com/project/techstore/order/OrderFlowTest.java` (MockMvc qua Security, test `ORD-01..11`, gồm `O1`, `O2`, `O3`, `O4`).
2. Chạy baseline ghi vào `specs/order-results.md`, rồi fix từng bug P0 → P1.
3. Chạy regression toàn bộ `com.project.techstore.order.*` (bao gồm `CheckoutFlowTest`, `PaymentFlowTest`, `OrderFlowTest`) + rebuild Docker backend.
