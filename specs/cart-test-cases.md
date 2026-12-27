# CART — Giỏ hàng

**Trạng thái: bản đề xuất để duyệt, chưa chạy bộ ca dưới đây.** Branch `fixbug/shopping-cart-module`. [Kế hoạch tổng thể](master-test-plan.md) · [API](api-inventory.md).

## Cách đọc và chuẩn bị

- P0 chặn phát hành nếu sai tiền, sai số lượng tồn kho, rò rỉ giỏ giữa các tài khoản hoặc cho phép đặt hàng biến thể không hợp lệ. P1 luồng chính và trải nghiệm cập nhật.
- Mặc định dùng tài khoản thử A và B đều là `USER` hoạt động, hai biến thể sản phẩm có tồn kho biết trước (`V1` stock=5, `V2` stock=2) và một biến thể hết hàng/ngừng bán.
- API nằm dưới `/api/v1/cart`.
- **C1–C4** là các phát hiện khi khảo sát mã nguồn và đề xuất nghiệp vụ cần duyệt trước khi chốt assertion đánh trượt.

## 1. Quyền truy cập & tách biệt giỏ hàng

Nguồn [CartController](../backend/src/main/java/com/project/techstore/cart/controller/CartController.java), [CartService](../backend/src/main/java/com/project/techstore/cart/service/CartService.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| CART-01 | P0 | API | Khách chưa đăng nhập gọi `GET /cart`, `POST /cart/items`, `PUT /cart/items/1`, `DELETE /cart/items/1`, `DELETE /cart` | Tất cả trả 401, không trả hoặc sửa dữ liệu |
| CART-02 | P0 | API + UI | A có món hàng `itemA` trong giỏ; B gọi `GET /cart`, `PUT /cart/items/{itemA}`, `DELETE /cart/items/{itemA}` | `GET /cart` của B không chứa `itemA`; `PUT`/`DELETE` trả 404 `RESOURCE_NOT_FOUND`, giỏ của A không đổi |

## 2. Thêm vào giỏ hàng

Nguồn [CartService](../backend/src/main/java/com/project/techstore/cart/service/CartService.java), [AddToCartRequest](../backend/src/main/java/com/project/techstore/cart/dto/AddToCartRequest.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| CART-03 | P0 | API + UI | A thêm `V1` (SL 2), sau đó thêm lại `V1` (SL 1), rồi thêm `V2` (SL 1) | Giỏ có đúng 2 dòng (`V1` SL 3, `V2` SL 1), `totalItems = 4`, `totalPrice` cộng đúng từng `subTotal` |
| CART-04 | P0 | API | Thêm `quantity = 0`, `quantity = -1`, `variantId` không tồn tại, `quantity > stock`, hoặc tổng `existing + add > stock` | Trả 400 (validation hoặc `OUT_OF_STOCK` / `PRODUCT_NOT_FOUND`), không tạo dòng mới hay vượt tồn kho |
| CART-05 | P0 | API | Thêm biến thể có `status != "ACTIVE"` hoặc sản phẩm gốc `status != ACTIVE` (C3) | Từ chối thêm vào giỏ (400), không cho phép thêm hàng ngừng bán |

## 3. Cập nhật số lượng, xóa & làm trống giỏ

Nguồn [CartView](../frontend/src/views/CartView.vue), [cart.ts](../frontend/src/stores/cart.ts), [CartService](../backend/src/main/java/com/project/techstore/cart/service/CartService.java), [UpdateCartItemRequest](../backend/src/main/java/com/project/techstore/cart/dto/UpdateCartItemRequest.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| CART-06 | P0 | UI + API | Trong `CartView`, món hàng đang có SL 1, người dùng bấm nút `-` (C1) | Không báo lỗi 400 im lặng; xóa món hàng khỏi giỏ (`DELETE` hoặc chấp nhận `0` để xóa) và cập nhật tổng tiền |
| CART-07 | P0 | API | Gửi `PUT /cart/items/{id}` với `quantity = -1` | Trả 400 validation error, giữ nguyên số lượng cũ |
| CART-08 | P0 | UI + API | Tăng số lượng lên đúng `stock`, sau đó bấm `+` lên `stock + 1` (C2) | Bằng `stock` thành công; vượt `stock` API trả 400 `OUT_OF_STOCK`, UI hiển thị toast lỗi và disable nút `+` khi đạt trần tồn kho |
| CART-09 | P1 | UI + API | Bấm `✕` xóa 1 món hàng; gọi `DELETE /cart` làm trống giỏ | Món bị xóa đúng, khi giỏ trống hiển thị trạng thái empty cart; làm trống giỏ không ảnh hưởng user khác |

## 4. Đồng bộ giá, tồn kho & reload

Nguồn [CartView](../frontend/src/views/CartView.vue), [CartItemResponse](../backend/src/main/java/com/project/techstore/cart/dto/CartItemResponse.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| CART-10 | P0 | UI + API | A thêm hàng rồi tải lại trang `/cart` | Giỏ hàng, số lượng, đơn giá, thành tiền và tổng tiền giữ nguyên đúng từ server |
| CART-11 | P0 | API | Đơn giá của `V1` đổi từ 10.000.000đ sang 12.000.000đ sau khi đã thêm vào giỏ, gọi `GET /cart` | Trả đúng đơn giá mới 12.000.000đ, `subTotal` và `totalPrice` tính lại theo giá mới |
| CART-12 | P1 | UI + API | Tồn kho `V1` giảm xuống nhỏ hơn số lượng trong giỏ (`stock < quantity`) rồi mở `/cart` (C4) | `CartItemResponse.stock` phản ánh tồn mới; UI hiển thị cảnh báo thiếu hàng / hết hàng rõ ràng trước khi bấm đặt hàng |

## Quyết định nghiệp vụ đề xuất

| Mã | Điều quan sát được | Đề xuất để duyệt |
|---|---|---|
| C1 | `CartView.vue` (dòng 54) gọi `cartStore.updateQuantity(item.id, item.quantity - 1)` kể cả khi `quantity === 1` → gửi `quantity: 0` lên `PUT /cart/items/{id}`. Backend `UpdateCartItemRequest` có `@Min(1)` nên **trả 400** (dù `CartService.updateQuantity` có nhánh `if (quantity <= 0) cart.removeItem(item)`), làm nút `-` ở SL 1 **chết hoàn toàn / unhandled promise rejection**. | Trong `CartView.vue`, khi `item.quantity <= 1`, bấm `-` gọi `removeItem(item.id)` (hoặc disable `-` ở SL 1); đồng thời hiển thị `toast.error` nếu `updateQuantity` / `removeItem` thất bại. |
| C2 | `CartView.vue` không bắt lỗi khi bấm `+` vượt `stock` (gây **unhandled rejection**, không hiện thông báo lỗi) và không `disabled` nút `+` khi `item.quantity >= item.stock`. | Thêm `disabled` khi `item.stock !== undefined && item.quantity >= item.stock`, đồng thời bọc `try/catch` hiện `toast.error(err.message)` trong handler tăng/giảm/xóa. |
| C3 | `CartService.addToCart` chỉ kiểm tra `variant.getStock() < request.getQuantity()`, **chưa kiểm tra** `variant.getStatus()` hay `product.getStatus()` — cho phép thêm biến thể/sản phẩm ngừng bán (`INACTIVE`) vào giỏ. | Từ chối thêm vào giỏ khi `!"ACTIVE".equalsIgnoreCase(variant.getStatus())` hoặc `product.getStatus() != ProductStatus.ACTIVE`. |
| C4 | `CartView.vue` không hiển thị cảnh báo khi `item.stock !== undefined && item.stock < item.quantity` (hoặc `stock === 0`). | Hiển thị badge cảnh báo ngắn gọn ngay dưới thông tin biến thể khi hết hàng hoặc vượt tồn kho. |

## Thứ tự thực thi sau khi duyệt

1. Viết `backend/src/test/java/com/project/techstore/cart/CartFlowTest.java` (MockMvc qua Security, test `CART-01..05`, `07..08`, `11`).
2. Viết `frontend/src/views/__tests__/CartFlow.spec.ts` (test `C1`, `C2`, `C4`).
3. Viết `e2e/tests/cart-flows.spec.ts` (Playwright desktop + mobile).
4. Chạy baseline ghi vào `specs/cart-results.md`, rồi fix từng bug P0 → P1.
