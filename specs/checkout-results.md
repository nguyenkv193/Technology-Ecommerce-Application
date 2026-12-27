# CHECKOUT — Kết quả kiểm thử local (baseline)

Branch `fixbug/checkout-module`. [12 ca gốc](checkout-test-cases.md). Chưa sửa nghiệp vụ. **Chưa đạt tiêu chí P0** do `K1`, `K3`, `K4`.

| Lớp | Đạt | Không đạt | Phạm vi |
|---|---:|---:|---|
| [Spring CHECKOUT/ORDER](../backend/src/test/java/com/project/techstore/order/CheckoutFlowTest.java) | 29 | 5 | `OrderControllerTest` (6), `OrderServiceTest` (6), `PaymentGatewayServiceTest` (4), `SepayWebhookServiceTest` (5), `CheckoutFlowTest` (13: 8 đạt, 5 lỗi chủ đích `K1`, `K2` ×3, `K4`) |
| [Vitest frontend](../frontend/src/views/__tests__/CheckoutFlow.spec.ts) | 5 | 2 | `CartView.spec.ts` (4), `CheckoutFlow.spec.ts` (3: 1 đạt, 2 lỗi chủ đích `K2`, `K3`) |
| [Playwright E2E](../e2e/tests/checkout-flows.spec.ts) | 2 | 2 | 2 kịch bản × 2 cấu hình Chromium (`desktop` và `mobile`) |
| Tổng lượt | 36 | 9 | 45 lượt, khoanh vùng đúng 4 lỗi thật (`K1`–`K4`) |

## 4 nhóm phát hiện cần xử lý

| Bug | Ưu tiên | Ca | Thực tế khi tái hiện | Tiêu chí retest |
|---|---|---|---|---|
| **BUG-01** | **P0** | `CHK-07` (`K1`) | Biến thể hoặc sản phẩm `INACTIVE` vẫn đặt hàng được khi checkout (trừ tồn kho và tạo đơn). | Từ chối bằng 400 `INVALID_REQUEST`, giữ nguyên tồn kho và giỏ hàng. |
| **BUG-02** | **P0** | `CHK-04` (`K4`) | Gửi `"paymentMethod": null` tạo đơn với `paymentMethod = null` (ghi đè `@Builder.Default`). | Fallback an toàn về `PaymentMethod.COD`. |
| **BUG-03** | **P0** | `CHK-11` (`K3`) | Trigger submit form 2 lần khi API checkout đang chờ gọi `orderApi.checkout` **2 lần**. | Guard `if (submitting.value) return` ở đầu `handleCheckout`, chỉ gọi đúng 1 lần. |
| **BUG-04** | **P1** | `CHK-04` (`K2`) | `CreateOrderFromCartRequest.phoneNumber` và `CartView.vue` chấp nhận `"123"`, `"0212345678"`, `"0\|12345678"`. | Đồng bộ regex `^(0\|\+84)[35789][0-9]{8}$` ở cả UI và API. |

## Chạy lại

- Trong `backend/` dùng JDK 21: `.\gradlew.bat test --tests "com.project.techstore.order.*"`.
- Trong `frontend/`: `npm test -- CheckoutFlow CartView`.
- Trong `e2e/`: `npx playwright test tests/checkout-flows.spec.ts --workers=2`.
