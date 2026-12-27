# PAY — Kết quả kiểm thử local (baseline)

Branch `fixbug/payment-module`. [12 ca gốc](payment-test-cases.md). Chưa sửa nghiệp vụ. **Chưa đạt tiêu chí P0** do `P1`, `P2`, `P3`.

| Lớp | Đạt | Không đạt | Phạm vi |
|---|---:|---:|---|
| [Spring PAY/ORDER](../backend/src/test/java/com/project/techstore/order/PaymentFlowTest.java) | 25 | 3 | `OrderControllerTest` (6), `OrderServiceTest` (6), `PaymentGatewayServiceTest` (4), `SepayWebhookServiceTest` (5), `PaymentFlowTest` (7: 4 đạt, 3 lỗi chủ đích `P1`, `P2`, `P3`) |
| [Vitest frontend](../frontend/src/views/__tests__/PaymentResultView.spec.ts) | 1 | 1 | `PaymentResultView.spec.ts` (2: 1 đạt, 1 lỗi chủ đích `P4`) |
| [Playwright E2E](../e2e/tests/payment-flows.spec.ts) | 4 | 0 | 2 kịch bản × 2 cấu hình Chromium (`desktop` và `mobile`) |
| Tổng lượt | 30 | 4 | 34 lượt, khoanh vùng đúng 4 lỗi thật (`P1`–`P4`) |

## 4 nhóm phát hiện cần xử lý

| Bug | Ưu tiên | Ca | Thực tế khi tái hiện | Tiêu chí retest |
|---|---|---|---|---|
| **BUG-01** | **P0** | `PAY-07` (`P1`) | IPN VNPay `00` đến trễ cho đơn `CANCELLED` vẫn chuyển đơn sang `PAID`; `/vnpay/return` luôn redirect `status=success` khi chữ ký hợp lệ. | Không chuyển đơn `CANCELLED` sang `PAID` (`RspCode=02`); `/vnpay/return` redirect `status=failed`. |
| **BUG-02** | **P0** | `PAY-11` (`P2`) | `confirmSimulatedPayment` không kiểm tra đơn đã `PAID` → gửi `FAILED` ghi đè `PAID` thành `FAILED`, gửi lặp `SUCCESS` sinh thêm giao dịch. | Từ chối bằng 400 `INVALID_REQUEST`, giữ nguyên `PAID` và số lượng giao dịch. |
| **BUG-03** | **P0** | `PAY-03` (`P3`) | `createPaymentUrl` vẫn tạo URL thanh toán cho đơn `VNPAY` đã quá `paymentExpiresAt`. | Từ chối bằng 400 `INVALID_REQUEST` khi `paymentExpiresAt` đã qua. |
| **BUG-04** | **P1** | `PAY-12` (`P4`) | `PaymentResultView.vue` `submitSimulated` gọi API 2 lần khi click liên tiếp trước lúc DOM kịp cập nhật `disabled`. | Guard `if (processing.value) return`, chỉ gọi đúng 1 lần. |

## Chạy lại

- Trong `backend/` dùng JDK 21: `.\gradlew.bat test --tests "com.project.techstore.order.*"`.
- Trong `frontend/`: `npm test -- PaymentResultView`.
- Trong `e2e/`: `npx playwright test tests/payment-flows.spec.ts --workers=2`.
