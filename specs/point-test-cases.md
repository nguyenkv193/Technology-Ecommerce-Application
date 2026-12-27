# POINT — Điểm thưởng TechRewards

**Trạng thái: bản đề xuất để duyệt, chưa chạy bộ ca dưới đây.** Branch `fixbug/point-module` (tách từ `develop`). [Kế hoạch tổng thể](master-test-plan.md) · [API](api-inventory.md).

## Cách đọc và chuẩn bị

- P0 chặn phát hành nếu trừ điểm âm, cộng/hoàn điểm hai lần, hoặc lệch giữa số dư `users.reward_points` và sổ cái `point_transactions`. P1 luồng chính và UX.
- Quy tắc quy đổi: **1 điểm = 100 đồng**. Trần dùng điểm cho mỗi đơn = `min(số dư, floor(totalAmount / 100))`.
- **PT1–PT3** là các phát hiện khi khảo sát mã nguồn và đề xuất nghiệp vụ cần duyệt trước khi chốt assertion đánh trượt.

## 1. Quy đổi điểm khi Checkout

Nguồn [OrderService](../backend/src/main/java/com/project/techstore/order/service/OrderService.java), [UserRepository](../backend/src/main/java/com/project/techstore/user/repository/UserRepository.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| PT-01 | P0 | API | Checkout với `pointsToUse = 0` và với đúng trần `min(balance, floor(totalAmount / 100))` | 0: không trừ điểm, không tạo `REDEEM`. Đúng trần: trừ đúng số điểm, `discountAmount = points * 100`, `finalAmount = totalAmount - discountAmount` |
| PT-02 | P0 | API | Checkout với `pointsToUse > balance`, `pointsToUse > floor(totalAmount / 100)`, hoặc `pointsToUse < 0` | Tất cả trả 400, không tạo đơn, số dư điểm giữ nguyên |
| PT-03 | P0 | API | Hai checkout đồng thời cùng tiêu số dư điểm của 1 user (PT2) | Trừ điểm nguyên tử (`decrementRewardPointsIfAvailable`), không bao giờ làm số dư điểm bị âm |

## 2. Hoàn điểm khi hủy / hết hạn đơn

Nguồn [OrderService](../backend/src/main/java/com/project/techstore/order/service/OrderService.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| PT-04 | P0 | API | Hủy đơn có `pointsUsed = 500` (qua customer cancel, admin cancel, hoặc hết hạn QR) | Cộng lại đúng 500 điểm, tạo đúng 1 `PointTransaction` loại `REFUND` (`+500`) |
| PT-05 | P0 | API | Gọi hoàn điểm / hết hạn lặp lại 2 lần trên cùng đơn | Chỉ có đúng 1 giao dịch `REFUND`, số dư không tăng thêm |

## 3. Tích điểm khi giao & thanh toán (`DELIVERED` + `PAID`)

Nguồn [OrderService](../backend/src/main/java/com/project/techstore/order/service/OrderService.java), [PaymentGatewayService](../backend/src/main/java/com/project/techstore/order/service/PaymentGatewayService.java), [SepayWebhookService](../backend/src/main/java/com/project/techstore/order/service/SepayWebhookService.java), [V18 migration](../backend/src/main/resources/db/migration/V18__add_loyalty_points.sql).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| PT-06 | P0 | API | Đơn COD chuyển `DELIVERED` + `PAID` (và lặp lại) | Cộng `pointsEarned` đúng 1 lần, tạo đúng 1 `PointTransaction` loại `EARN` |
| PT-07 | P0 | API | Đơn `PENDING`/`CONFIRMED`/`SHIPPING` dù đã `PAID` | Chưa cộng điểm `EARN` cho tới khi `DELIVERED` |
| PT-08 | P0 | API | Đơn đang `DELIVERED` + `PENDING`, thanh toán online hoàn tất qua VNPay IPN / SePay webhook / sandbox (PT1) | Cộng điểm thưởng `EARN` đúng 1 lần |

## 4. Giao diện & lịch sử điểm

Nguồn [CartView](../frontend/src/views/CartView.vue), [UserController](../backend/src/main/java/com/project/techstore/user/controller/UserController.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| PT-09 | P0 | API | `GET /api/v1/users/me/points-history` | Trả 401 khi chưa đăng nhập; khi đã đăng nhập chỉ trả giao dịch của chính user đó |
| PT-10 | P1 | UI | Trong `CartView`, user chọn dùng tối đa điểm (vd 500 điểm), sau đó giảm SL/xóa bớt hàng khiến `maxUsablePoints` giảm xuống 200 (PT3) | `checkoutForm.pointsToUse` tự động clamp xuống `<= 200`, `finalCheckoutAmount` không bị lệch |

## Quyết định nghiệp vụ đề xuất

| Mã | Điều quan sát được | Đề xuất để duyệt |
|---|---|---|
| PT1 | `OrderService.awardPointsIfEligible` được gọi trong `updateOrderStatus` và `confirmPayment`, **nhưng không được gọi** trong `PaymentGatewayService.markOrderPaid` hay `SepayWebhookService.processVerifiedWebhook` → đơn `DELIVERED` nhưng thanh toán sau qua VNPay/SePay sẽ **không được cộng điểm**. | Expose `awardPointsIfEligible(Order)` (package-private/public) hoặc gọi từ `PaymentGatewayService` & `SepayWebhookService` khi đơn chuyển `PAID`. |
| PT2 | `V18__add_loyalty_points.sql` tạo **index thường** `idx_point_tx_order_type` (không `UNIQUE`), và `OrderService` dùng read-modify-write `user.getRewardPoints()` → có rủi ro race condition khi 2 request đồng thời (đã nêu trong `master-test-plan.md`). | Thêm migration `V26__unique_point_tx_order_type.sql` (`CREATE UNIQUE INDEX` cho `(order_id, type) WHERE order_id IS NOT NULL`) và cập nhật trừ điểm an toàn (`UPDATE users SET reward_points = reward_points - :points WHERE id = :id AND reward_points >= :points`). |
| PT3 | Trong `CartView.vue`, `clampPointsToUse` chỉ chạy khi `@input` trên ô nhập điểm → nếu tổng giỏ giảm do bấm `-` hoặc xóa món, `checkoutForm.pointsToUse` giữ nguyên giá trị cũ vượt `maxUsablePoints`. | Thêm `watch(maxUsablePoints, (max) => { if ((checkoutForm.pointsToUse || 0) > max) checkoutForm.pointsToUse = max })`. |
