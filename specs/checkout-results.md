# CHECKOUT — Kết quả kiểm thử local

Mốc `8aa274b` trên branch `fixbug/checkout-module`. [12 ca gốc](checkout-test-cases.md). Đã xử lý toàn bộ 4 nhóm phát hiện (3 P0, 1 P1) và chạy regression đầy đủ. **Đã đạt tiêu chí P0**.

| Lớp | Đạt | Không đạt | Phạm vi |
|---|---:|---:|---|
| [Spring CHECKOUT/ORDER](../backend/src/test/java/com/project/techstore/order/CheckoutFlowTest.java) | 34 | 0 | `OrderControllerTest` (6), `OrderServiceTest` (6), `PaymentGatewayServiceTest` (4), `SepayWebhookServiceTest` (5), `CheckoutFlowTest` (13) |
| [Vitest frontend](../frontend/src/views/__tests__/CheckoutFlow.spec.ts) | 145 | 0 | Toàn bộ 28/28 file test frontend, gồm `CheckoutFlow`, `CartView`, `CartFlow`, `UserProfileAndCart` |
| [Playwright E2E](../e2e/tests/checkout-flows.spec.ts) | 4 | 0 | 2 kịch bản × 2 cấu hình Chromium (`desktop` và `mobile`), chạy trên container Docker đã rebuild (`frontend`, `backend`) |
| Tổng lượt | 183 | 0 | Không còn test lỗi ở cả 3 tầng |

## 4 nhóm phát hiện đã xử lý

| Bug | Ưu tiên | Ca | Trạng thái | Commit | Nội dung xử lý |
|---|---|---|---|---|---|
| **BUG-01** | **P0** | `CHK-07` (`K1`) | Đã đạt | `320dddf` | Chặn checkout biến thể hoặc sản phẩm `INACTIVE` trước khi trừ tồn kho |
| **BUG-02** | **P0** | `CHK-04` (`K4`) | Đã đạt | `d12c814` | Fallback `paymentMethod == null` về `PaymentMethod.COD` |
| **BUG-03** | **P0** | `CHK-11` (`K3`) | Đã đạt | `9b6ebb2` | Guard `if (submitting.value) return` chống submit lặp ở `CartView.vue` |
| **BUG-04** | **P1** | `CHK-04` (`K2`) | Đã đạt | `8aa274b` | Đồng bộ validate regex SĐT VN `^(0\|\+84)[35789][0-9]{8}$` ở `CreateOrderFromCartRequest` và `CartView.vue` |

## Chạy lại

- Trong `backend/` dùng JDK 21: `.\gradlew.bat test --tests "com.project.techstore.order.*"`.
- Trong `frontend/`: `npm test`.
- Trong `e2e/`: `npx playwright test tests/checkout-flows.spec.ts --workers=2`.
