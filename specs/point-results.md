# POINT — Kết quả kiểm thử local

Mốc `361e762` trên branch `fixbug/point-module`. [10 ca gốc](point-test-cases.md). Đã xử lý toàn bộ 3 nhóm phát hiện (2 P0, 1 P1) và chạy regression đầy đủ. **Đã đạt tiêu chí P0**.

| Lớp | Đạt | Không đạt | Phạm vi |
|---|---:|---:|---|
| [Spring ORDER/POINT](../backend/src/test/java/com/project/techstore/order/PointFlowTest.java) | 46 | 0 | `PointFlowTest` (5), `CheckoutFlowTest` (13), `PaymentFlowTest` (7), `OrderControllerTest` (6), `OrderServiceTest` (6), `PaymentGatewayServiceTest` (4), `SepayWebhookServiceTest` (5) |
| [Vitest frontend](../frontend/src/views/__tests__/PointFlow.spec.ts) | 148 | 0 | Toàn bộ 30/30 file test frontend, gồm `PointFlow`, `CheckoutFlow`, `CartFlow`, `CartView` |
| Tổng lượt | 194 | 0 | Docker containers `frontend` và `backend` đã rebuild |

## 3 nhóm phát hiện đã xử lý

| Bug | Ưu tiên | Ca | Trạng thái | Commit | Nội dung xử lý |
|---|---|---|---|---|---|
| **BUG-01** | **P0** | `PT-08` (`PT1`) | Đã đạt | `3b6815e` | Gọi `orderService.awardPointsIfEligible(order)` từ `PaymentGatewayService` và `SepayWebhookService` khi thanh toán online hoàn tất |
| **BUG-02** | **P0** | `PT-03` (`PT2`) | Đã đạt | `255e588` | Thêm migration `V26__unique_point_tx_order_type.sql` (`UNIQUE INDEX` cho `(order_id, type)`) và trừ điểm nguyên tử `decrementRewardPointsIfAvailable` |
| **BUG-03** | **P1** | `PT-10` (`PT3`) | Đã đạt | `361e762` | Thêm `watch(maxUsablePoints)` tự động clamp `pointsToUse` trong `CartView.vue` |

## Chạy lại

- Trong `backend/` dùng JDK 21: `.\gradlew.bat test --tests "com.project.techstore.order.*"`.
- Trong `frontend/`: `npm test`.
