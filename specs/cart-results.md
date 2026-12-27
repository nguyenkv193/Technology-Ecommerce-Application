# CART — Kết quả kiểm thử local

Mốc `b22744e` trên branch `fixbug/shopping-cart-module`. [12 ca gốc](cart-test-cases.md). Đã xử lý toàn bộ 4 nhóm phát hiện (3 P0, 1 P1) và chạy regression đầy đủ. **Đã đạt tiêu chí P0**.

| Lớp | Đạt | Không đạt | Phạm vi |
|---|---:|---:|---|
| [Spring CART](../backend/src/test/java/com/project/techstore/cart/CartFlowTest.java) | 17 | 0 | `CartControllerTest` (7), `CartServiceTest` (3), `CartFlowTest` (7) |
| [Vitest frontend](../frontend/src/views/__tests__/CartFlow.spec.ts) | 142 | 0 | Toàn bộ 27/27 file test frontend, gồm `CartFlow`, `CartView`, `cart.spec`, `UserProfileAndCart` |
| [Playwright E2E](../e2e/tests/cart-flows.spec.ts) | 8 | 0 | 4 kịch bản × 2 cấu hình Chromium (`desktop` và `mobile`), chạy trên container Docker đã rebuild (`frontend`, `backend`) |
| Tổng lượt | 167 | 0 | Không còn test lỗi ở cả 3 tầng |

## 4 nhóm phát hiện đã xử lý

| Bug | Ưu tiên | Ca | Trạng thái | Commit | Nội dung xử lý |
|---|---|---|---|---|---|
| **BUG-01** | **P0** | `CART-06` (`C1`) | Đã đạt | `1a5057c` | Bấm `-` khi số lượng = 1 gọi `removeItem` thay vì gửi `quantity: 0` |
| **BUG-02** | **P0** | `CART-08` (`C2`) | Đã đạt | `1a5057c` | Disable nút `+` khi `quantity >= stock` và bọc `try/catch` hiện `toast.error` |
| **BUG-03** | **P0** | `CART-05` (`C3`) | Đã đạt | `b567776` | Từ chối thêm biến thể hoặc sản phẩm `INACTIVE` vào giỏ hàng |
| **BUG-04** | **P1** | `CART-12` (`C4`) | Đã đạt | `b22744e` | Hiển thị cảnh báo `[data-testid="cart-stock-warning"]` khi `stock < quantity` hoặc hết hàng |

## Chạy lại

- Trong `backend/` dùng JDK 21: `.\gradlew.bat test --tests "com.project.techstore.cart.*"`.
- Trong `frontend/`: `npm test`.
- Trong `e2e/`: `npx playwright test tests/cart-flows.spec.ts --workers=2`.
