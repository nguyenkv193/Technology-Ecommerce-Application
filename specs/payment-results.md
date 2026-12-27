# PAY — Kết quả kiểm thử local

Mốc `614ba5b` trên branch `fixbug/payment-module`. [12 ca gốc](payment-test-cases.md). Đã xử lý toàn bộ 4 nhóm phát hiện (3 P0, 1 P1) và chạy regression đầy đủ. **Đã đạt tiêu chí P0**.

| Lớp | Đạt | Không đạt | Phạm vi |
|---|---:|---:|---|
| [Spring PAY/ORDER](../backend/src/test/java/com/project/techstore/order/PaymentFlowTest.java) | 41 | 0 | `OrderControllerTest` (6), `OrderServiceTest` (6), `PaymentGatewayServiceTest` (4), `SepayWebhookServiceTest` (5), `CheckoutFlowTest` (13), `PaymentFlowTest` (7) |
| [Vitest frontend](../frontend/src/views/__tests__/PaymentResultView.spec.ts) | 147 | 0 | Toàn bộ 29/29 file test frontend, gồm `PaymentResultView.spec.ts`, `CheckoutFlow`, `CartFlow`, `CartView` |
| [Playwright E2E](../e2e/tests/payment-flows.spec.ts) | 4 | 0 | 2 kịch bản × 2 cấu hình Chromium (`desktop` và `mobile`), chạy trên container Docker đã rebuild (`frontend`, `backend`) |
| Tổng lượt | 192 | 0 | Không còn test lỗi ở cả 3 tầng |

## 4 nhóm phát hiện đã xử lý

| Bug | Ưu tiên | Ca | Trạng thái | Commit | Nội dung xử lý |
|---|---|---|---|---|---|
| **BUG-01** | **P0** | `PAY-07` (`P1`) | Đã đạt | `c02a299` | Từ chối IPN VNPay `00` đến trễ cho đơn `CANCELLED` (`RspCode=02`) và đồng bộ `/vnpay/return` redirect `status=failed` |
| **BUG-02** | **P0** | `PAY-11` (`P2`) | Đã đạt | `66991f2` | Chặn `confirmSimulatedPayment` sửa đổi đơn đã `PAID` |
| **BUG-03** | **P0** | `PAY-03` (`P3`) | Đã đạt | `614ba5b` | Chặn tạo payment URL và sandbox confirm cho đơn đã quá `paymentExpiresAt` |
| **BUG-04** | **P1** | `PAY-12` (`P4`) | Đã đạt | `4c4de4b` | Guard `if (!orderCode.value \|\| processing.value) return` ở `PaymentResultView.vue` |

## Chạy lại

- Trong `backend/` dùng JDK 21: `.\gradlew.bat test --tests "com.project.techstore.order.*"`.
- Trong `frontend/`: `npm test`.
- Trong `e2e/`: `npx playwright test tests/payment-flows.spec.ts --workers=2`.
