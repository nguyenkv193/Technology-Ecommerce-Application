# POINT — Kết quả kiểm thử local (baseline)

Branch `fixbug/point-module`. [10 ca gốc](point-test-cases.md). Chưa sửa nghiệp vụ. **Chưa đạt tiêu chí P0** do `PT1` và `PT2`.

| Lớp | Đạt | Không đạt | Phạm vi |
|---|---:|---:|---|
| [Spring POINT](../backend/src/test/java/com/project/techstore/order/PointFlowTest.java) | 4 | 1 | `PointFlowTest` (5: 4 đạt, 1 lỗi chủ đích `PT1`) |
| [Vitest frontend](../frontend/src/views/__tests__/PointFlow.spec.ts) | 0 | 1 | `PointFlow.spec.ts` (1: lỗi chủ đích `PT3`) |
| Tổng lượt | 4 | 2 | Khoanh vùng 3 nhóm xử lý (`PT1`, `PT2`, `PT3`) |

## 3 nhóm phát hiện cần xử lý

| Bug | Ưu tiên | Ca | Thực tế / Rủi ro | Tiêu chí retest |
|---|---|---|---|---|
| **BUG-01** | **P0** | `PT-08` (`PT1`) | Webhook SePay / VNPay hoàn tất trên đơn đã `DELIVERED` không gọi `awardPointsIfEligible` → user mất điểm thưởng. | Cộng `pointsEarned` đúng 1 lần khi đơn vừa đạt `DELIVERED` + `PAID`. |
| **BUG-02** | **P0** | `PT-03` (`PT2`) | `V18` chưa có `UNIQUE INDEX` trên `(order_id, type)` và trừ điểm bằng read-modify-write → rủi ro race condition. | Thêm migration `V26` unique index và `decrementRewardPointsIfAvailable` nguyên tử trong `UserRepository`. |
| **BUG-03** | **P1** | `PT-10` (`PT3`) | `CartView.vue` không tự clamp `pointsToUse` khi tổng giỏ hàng giảm (`200000` kẹt dù trần còn `100000`). | Thêm `watch(maxUsablePoints)` tự động clamp. |

## Chạy lại

- Trong `backend/` dùng JDK 21: `.\gradlew.bat test --tests "com.project.techstore.order.*"`.
- Trong `frontend/`: `npm test -- PointFlow CartView`.
