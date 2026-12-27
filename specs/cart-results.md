# CART — Kết quả kiểm thử local (baseline)

Branch `fixbug/shopping-cart-module`. [12 ca gốc](cart-test-cases.md). Chưa sửa nghiệp vụ. **Chưa đạt tiêu chí P0** do `C1`, `C2`, `C3`.

| Lớp | Đạt | Không đạt | Phạm vi |
|---|---:|---:|---|
| [Spring CART](../backend/src/test/java/com/project/techstore/cart/CartFlowTest.java) | 16 | 1 | `CartControllerTest` (7), `CartServiceTest` (3), `CartFlowTest` (7: 6 đạt, 1 lỗi chủ đích `C3`) |
| [Vitest frontend](../frontend/src/views/__tests__/CartFlow.spec.ts) | 14 | 3 | `cart.spec.ts` (7), `CartView.spec.ts` (4), `UserProfileAndCart.spec.ts` (3), `CartFlow.spec.ts` (3: 3 lỗi chủ đích `C1`, `C2`, `C4`) |
| [Playwright E2E](../e2e/tests/cart-flows.spec.ts) | 2 | 6 | 4 kịch bản × 2 cấu hình Chromium (`desktop` và `mobile`) |
| Tổng lượt | 32 | 10 | 42 lượt, khoanh vùng đúng 4 lỗi thật (`C1`–`C4`) |

## 4 nhóm phát hiện cần xử lý

| Bug | Ưu tiên | Ca | Thực tế khi tái hiện | Tiêu chí retest |
|---|---|---|---|---|
| **BUG-01** | **P0** | `CART-06` (`C1`) | Bấm `-` khi số lượng = 1 gọi `PUT /cart/items/{id}` với `quantity: 0`, backend trả 400. | Bấm `-` ở SL 1 gọi `removeItem` để xóa món khỏi giỏ. |
| **BUG-02** | **P0** | `CART-08` (`C2`) | Nút `+` không disable khi `quantity >= stock` và không bắt lỗi hiện toast khi API trả lỗi. | Disable `+` khi đạt trần `stock`; bọc `try/catch` hiện `toast.error` cho các thao tác số lượng/xóa. |
| **BUG-03** | **P0** | `CART-05` (`C3`) | `CartService.addToCart` vẫn cho thêm biến thể hoặc sản phẩm `INACTIVE` vào giỏ (trả 200). | Trả 400 khi `variant.status != ACTIVE` hoặc `product.status != ACTIVE`. |
| **BUG-04** | **P1** | `CART-12` (`C4`) | `CartView.vue` không hiển thị cảnh báo khi `stock < quantity` hoặc hết hàng (`stock === 0`). | Hiển thị `[data-testid="cart-stock-warning"]` rõ ràng dưới thông tin biến thể. |

## Chạy lại

- Trong `backend/` dùng JDK 21: `.\gradlew.bat test --tests "com.project.techstore.cart.*"`.
- Trong `frontend/`: `npm test -- CartFlow CartView cart.spec`.
- Trong `e2e/`: `npx playwright test tests/cart-flows.spec.ts --workers=2`.
