# PAY — Thanh toán (COD, VietQR/SePay, VNPay)

**Trạng thái: bản đề xuất để duyệt, chưa chạy bộ ca dưới đây.** Branch `fixbug/payment-module`. [Kế hoạch tổng thể](master-test-plan.md) · [API](api-inventory.md).

## Cách đọc và chuẩn bị

- P0 chặn phát hành nếu ghi nhận tiền hai lần, ghi đè trạng thái `PAID` bằng `FAILED`, tự động xác nhận thanh toán cho đơn `CANCELLED`, sai chữ ký/quyền truy cập, hoặc hoàn kho/điểm nhiều lần. P1 luồng chính và UX.
- Dùng dữ liệu mô phỏng (VNPay mock signature bằng `HmacSHA512`, SePay mock bằng `Apikey` và `HmacSHA256`), không gọi cổng thanh toán thật.
- **P1–P4** là các phát hiện khi khảo sát mã nguồn và đề xuất nghiệp vụ cần duyệt trước khi chốt assertion đánh trượt.

## 1. Tạo URL thanh toán & Đổi phương thức

Nguồn [PaymentGatewayController](../backend/src/main/java/com/project/techstore/order/controller/PaymentGatewayController.java), [PaymentGatewayService](../backend/src/main/java/com/project/techstore/order/service/PaymentGatewayService.java), [OrderService](../backend/src/main/java/com/project/techstore/order/service/OrderService.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| PAY-01 | P0 | API | Khách chưa đăng nhập gọi `create-url`, `sandbox/confirm`, `payment-method` | Trả 401 |
| PAY-02 | P0 | API | User B gọi `create-url`, `sandbox/confirm`, `payment-method` lên đơn của User A | Trả 403 `ACCESS_DENIED` |
| PAY-03 | P0 | API | Gọi `create-url` với đơn `COD`, `CANCELLED`, `PAID`, hoặc **đơn `VNPAY` đã quá `paymentExpiresAt`** (P3) | Từ chối bằng 400 `INVALID_REQUEST`, không phát sinh URL thanh toán mới |
| PAY-04 | P1 | API | Đổi phương thức `VNPAY → BANK_TRANSFER → COD` khi `PENDING`; thử đổi khi `PAID` hoặc `CANCELLED` | `PENDING` đổi thành công và cập nhật `paymentExpiresAt`; `PAID`/`CANCELLED` bị từ chối 400 |

## 2. VNPay IPN & Return

Nguồn [PaymentGatewayService](../backend/src/main/java/com/project/techstore/order/service/PaymentGatewayService.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| PAY-05 | P0 | API | Gửi IPN VNPay ký hợp lệ (`RspCode=00`, `TxnStatus=00`, đúng số tiền), sau đó gửi lặp cùng IPN | Lần đầu trả `RspCode=00`, đơn chuyển `PAID` + `CONFIRMED`; lần hai trả `RspCode=02` (`Order already confirmed`), không tạo thêm giao dịch |
| PAY-06 | P0 | API | Gửi IPN sai chữ ký, sai số tiền, hoặc không tìm thấy mã đơn | Lần lượt trả `97`, `04`, `01`; không thay đổi đơn hàng |
| PAY-07 | P0 | API | Gửi IPN `00` đến trễ cho **đơn đã `CANCELLED`** và mở `/payments/vnpay/return` (P1) | Không chuyển đơn `CANCELLED` sang `PAID`, trả mã lỗi (`RspCode=02` hoặc tương đương); `/vnpay/return` redirect `status=failed` khớp trạng thái server |

## 3. VietQR / SePay Webhook

Nguồn [PaymentWebhookController](../backend/src/main/java/com/project/techstore/order/controller/PaymentWebhookController.java), [SepayWebhookService](../backend/src/main/java/com/project/techstore/order/service/SepayWebhookService.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| PAY-08 | P0 | API | Webhook SePay hợp lệ (API Key hoặc HMAC-SHA256), đủ tiền, khớp mã đơn `BANK_TRANSFER` | Trả `MATCHED`, đơn chuyển `PAID` + `CONFIRMED`; gửi lặp cùng `id` trả `DUPLICATED` |
| PAY-09 | P0 | API | Webhook sai API Key/HMAC; thiếu tiền; sai loại giao dịch; đơn `CANCELLED`; đơn `COD` | Sai auth trả 401; các trường hợp còn lại bị bỏ qua (`IGNORED_*`), không chuyển `PAID` |

## 4. Hết hạn thanh toán & Sandbox mô phỏng

Nguồn [OrderService](../backend/src/main/java/com/project/techstore/order/service/OrderService.java), [OrderPaymentExpirationJob](../backend/src/main/java/com/project/techstore/order/service/OrderPaymentExpirationJob.java), [PaymentResultView](../frontend/src/views/PaymentResultView.vue).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| PAY-10 | P0 | Service | Đơn online (`BANK_TRANSFER`/`VNPAY`) quá hạn, có dùng điểm; gọi `expireOverdueQrOrders()` 2 lần liên tiếp | Lần đầu hủy đơn (`CANCELLED` + `FAILED`), hoàn kho và hoàn điểm đúng 1 lần; lần hai trả `0` |
| PAY-11 | P0 | API | Gọi `POST /payments/sandbox/confirm` với đơn đã `PAID` (thử gửi `FAILED` hoặc lặp `SUCCESS`) (P2) | Từ chối bằng 400 `INVALID_REQUEST`, **không ghi đè `PAID` thành `FAILED`** và không sinh thêm `PaymentTransaction` |
| PAY-12 | P1 | UI | Trên `/payment/result?gateway=VNPAY&simulated=true&...`, bấm nút xác nhận thanh toán 2 lần liên tiếp khi API chậm (P4) | Guard `processing` khóa gửi lặp, chỉ gọi `confirmSandboxPayment` đúng 1 lần |

## Quyết định nghiệp vụ đề xuất

| Mã | Điều quan sát được | Đề xuất để duyệt |
|---|---|---|
| P1 | `PaymentGatewayService.processVnPayIpn` **không kiểm tra `order.getOrderStatus() == OrderStatus.CANCELLED`** trước khi gọi `markOrderPaid(...)`, và `processVnPayReturn` luôn redirect `status=success` khi chữ ký hợp lệ bất kể IPN trả mã gì. | Kiểm tra `CANCELLED` trong `processVnPayIpn` (trả `RspCode=02`, không chuyển `PAID`), và trong `processVnPayReturn` chỉ redirect `status=success` khi `RspCode` là `"00"` hoặc `"02"` của đơn đang `PAID`. |
| P2 | `PaymentGatewayService.confirmSimulatedPayment` **không kiểm tra `order.getPaymentStatus() == PaymentStatus.PAID`** — gửi `FAILED` sẽ **ghi đè `PAID` thành `FAILED`**, và gửi lặp `SUCCESS` sẽ tạo thêm giao dịch `VNPAY-SIM-*` mới mỗi lần. | Chặn bằng 400 `INVALID_REQUEST` nếu đơn đã `PAID`. |
| P3 | `PaymentGatewayService.createPaymentUrl` không kiểm tra `order.getPaymentExpiresAt()` — vẫn tạo URL thanh toán cho đơn `VNPAY` đã quá hạn chờ job quét. | Từ chối bằng 400 nếu `paymentExpiresAt != null && paymentExpiresAt.isBefore(Instant.now())`. |
| P4 | `PaymentResultView.vue` `submitSimulated` chưa có `if (processing.value) return` ở đầu hàm. | Thêm guard chống bấm lặp. |

## Thứ tự thực thi sau khi duyệt

1. Viết `backend/src/test/java/com/project/techstore/order/PaymentFlowTest.java` (MockMvc qua Security, test `PAY-01..11`, gồm `P1`, `P2`, `P3`).
2. Viết `frontend/src/views/__tests__/PaymentResultView.spec.ts` (test `PAY-12` / `P4`).
3. Viết `e2e/tests/payment-flows.spec.ts` (Playwright desktop + mobile cho `/payment/result`).
4. Chạy baseline ghi vào `specs/payment-results.md`, rồi fix từng bug P0 → P1.
