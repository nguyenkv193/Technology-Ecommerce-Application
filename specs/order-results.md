# ORDER — Kết quả kiểm thử local (baseline)

Branch `fixbug/order-module`. [12 ca gốc](order-test-cases.md). Chưa sửa nghiệp vụ. **Chưa đạt tiêu chí P0** do `O1` (`ORD-09`) và `O2` (`ORD-10`).

| Lớp | Đạt | Không đạt | Phạm vi |
|---|---:|---:|---|
| [Spring ORDER](../backend/src/test/java/com/project/techstore/order/OrderFlowTest.java) | 2 | 4 | `OrderFlowTest` (6: `ord01_ord02`, `ord04_ord05_ord06` đạt; 4 lỗi chủ đích `O1`–`O4`) |

## 4 nhóm phát hiện cần xử lý

| Bug | Ưu tiên | Ca | Thực tế khi tái hiện | Tiêu chí retest |
|---|---|---|---|---|
| **BUG-01** | **P0** | `ORD-09` (`O1`) | Admin mở lại đơn `CANCELLED` sang `CONFIRMED` trả 200 (cho phép hoàn kho lần 2). | Từ chối 400 `INVALID_REQUEST`, giữ nguyên `CANCELLED`. |
| **BUG-02** | **P0** | `ORD-10` (`O2`) | Admin chuyển được `DELIVERED → CANCELLED` hoặc chuyển lùi trạng thái. | Từ chối 400 `INVALID_REQUEST`; vẫn cho giữ `DELIVERED` để cập nhật `paymentStatus`. |
| **BUG-03** | **P1** | `ORD-11` (`O3`) | Admin hủy đơn `PAID` qua `updateOrderStatus` không tự chuyển `REFUNDED`. | Tự động chuyển `PAID` → `REFUNDED` nếu không truyền `paymentStatus`. |
| **BUG-04** | **P1** | `ORD-08` (`O4`) | Admin đặt `paymentStatus = PAID` trong `updateOrderStatus` nhưng `paidAt` vẫn `null`. | Gán `paidAt = Instant.now()` khi `paidAt == null`. |

## Chạy lại

- Trong `backend/` dùng JDK 21: `.\gradlew.bat test --tests "com.project.techstore.order.*"`.
