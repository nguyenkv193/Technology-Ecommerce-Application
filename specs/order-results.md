# ORDER — Kết quả kiểm thử local

Mốc `94c9156` trên branch `fixbug/order-module`. [12 ca gốc](order-test-cases.md). Đã xử lý toàn bộ 4 nhóm phát hiện (2 P0, 2 P1) và chạy regression đầy đủ. **Đã đạt tiêu chí P0**.

| Lớp | Đạt | Không đạt | Phạm vi |
|---|---:|---:|---|
| [Spring ORDER/CHECKOUT/PAY](../backend/src/test/java/com/project/techstore/order/OrderFlowTest.java) | 47 | 0 | `OrderControllerTest` (6), `OrderServiceTest` (6), `OrderFlowTest` (6), `CheckoutFlowTest` (13), `PaymentFlowTest` (7), `PaymentGatewayServiceTest` (4), `SepayWebhookServiceTest` (5) |
| Vitest storefront (`OrdersView.spec.ts`) | 5 | 0 | Lọc, hiển thị và hủy đơn hàng trên storefront |
| Vitest admin (`OrderListView.spec.ts`) | 1 | 0 | Danh sách đơn hàng trên admin |
| Tổng lượt | 53 | 0 | Backend Docker container đã rebuild |

## 4 nhóm phát hiện đã xử lý

| Bug | Ưu tiên | Ca | Trạng thái | Commit | Nội dung xử lý |
|---|---|---|---|---|---|
| **BUG-01** | **P0** | `ORD-09` (`O1`) | Đã đạt | `802cc26` | Khóa `CANCELLED` là trạng thái cuối, ngăn mở lại và hoàn kho lần 2 |
| **BUG-02** | **P0** | `ORD-10` (`O2`) | Đã đạt | `802cc26` | Khóa `DELIVERED` là trạng thái cuối và chặn chuyển lùi (`CONFIRMED → PENDING`, `SHIPPING → PENDING/CONFIRMED`); vẫn cho giữ `DELIVERED` để cập nhật `paymentStatus` |
| **BUG-03** | **P1** | `ORD-11` (`O3`) | Đã đạt | `94c9156` | Tự động chuyển `paymentStatus` từ `PAID` → `REFUNDED` khi Admin hủy đơn không gửi `paymentStatus` |
| **BUG-04** | **P1** | `ORD-08` (`O4`) | Đã đạt | `94c9156` | Tự động gán `paidAt = Instant.now()` khi Admin đánh dấu `paymentStatus = PAID` |

## Chạy lại

- Trong `backend/` dùng JDK 21: `.\gradlew.bat test --tests "com.project.techstore.order.*"`.
- Trong `frontend/`: `npm test -- OrdersView`.
- Trong `admin/`: `npm test -- OrderListView`.
