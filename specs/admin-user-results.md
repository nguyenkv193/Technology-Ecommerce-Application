# ADM-USER — Kết quả kiểm thử

Branch: `fixbug/admin-user-module` · Ngày chạy baseline: 2026-12-27 · [Test cases](admin-user-test-cases.md) · [Kế hoạch tổng thể](master-test-plan.md)

## Tổng quan Baseline (trước khi sửa lỗi)

| Tầng | Bộ test | Kết quả |
|---|---|---|
| Spring MockMvc | `com.project.techstore.user.AdminUserFlowTest` | **5/6 PASS**, **1 FAIL** (`ADMU-06` — AU1) |
| Admin Vitest | `UserListView.spec.ts`, `DashboardView.spec.ts`, `AdminDashboardRevenue.spec.ts` | **1/3 PASS**, **2 FAIL** (`UserListView` — AU2, `AdminDashboardRevenue` — AU3) |
| Playwright E2E | `e2e/tests/admin-user-flows.spec.ts` (desktop + mobile) | **2/2 PASS** (sau khi thu hẹp locator `guestBtn` về navbar) |

## Chi tiết từng Test Case

| ID | Mức | Tầng | Baseline | Ghi chú |
|---|---|---|---|---|
| ADMU-01 | P0 | Spring MockMvc | PASS | Khách `401`, `USER` và `STAFF` `403` cho cả `GET /users/admin` và `PATCH /users/admin/{id}` |
| ADMU-02 | P0 | Spring MockMvc | PASS | `page=-1` clamp về `0`, `size=200` clamp về `100`, sort `createdAt DESC` |
| ADMU-03 | P0 | Spring MockMvc | PASS | Khóa (`BLOCKED`), mở khóa (`ACTIVE`), đổi role (`USER` → `STAFF`), body rỗng `400`, ID không tồn tại `404` |
| ADMU-04 | P0 | Spring MockMvc | PASS | Admin không thể tự set `BLOCKED`/`INACTIVE` hoặc tự hạ quyền `USER`/`STAFF` (`400`) |
| ADMU-05 | P0 | Spring MockMvc | PASS | Khi `BLOCKED`: token cũ `/profile` trả `401`, `/refresh` trả `403`, `/login` trả `403`; mở khóa `ACTIVE` dùng lại `200` |
| ADMU-06 | P0 | Spring MockMvc | **FAIL (AU1)** | Filter trả `401` cho `INACTIVE`, nhưng `/auth/login` không trả `403` (`AssertionError` tại `AdminUserFlowTest.java:315`) |
| ADMU-07 | P0 | Admin Vitest | **FAIL (AU2)** | `ConfirmModal` dùng `<Teleport to="body">`, nên `UserListView.spec.ts` tìm `'Khóa tài khoản người dùng?'` trong `wrapper.text()` bị fail |
| ADMU-08 | P0 | Admin Vitest | **FAIL (AU3)** | `DashboardView.spec.ts` PASS; `AdminDashboardRevenue.spec.ts` fail: kỳ vọng `10_000_000`, thực tế `15_000_000` do cộng cả đơn `CANCELLED` mang `paymentStatus = PAID` |
| ADMU-09 | P0 | E2E Playwright | PASS | Desktop & Mobile: khóa ở Admin (`3001`) làm văng phiên Storefront (`3000`) & chặn đăng nhập lại; mở khóa đăng nhập lại thành công |

## Danh sách lỗi / vấn đề đã xác nhận

1. **AU1 (Bug sản phẩm — Backend):** `AuthService.login` và `AuthService.ensureUserCanLogin` chỉ kiểm tra `UserStatus.BLOCKED`, chưa chặn `UserStatus.INACTIVE` (không nhất quán với `User.isEnabled()` và `JwtAuthenticationFilter`).
2. **AU2 (Lỗi test — Admin Vitest):** `admin/src/views/__tests__/UserListView.spec.ts` fail do `ConfirmModal.vue` dùng `<Teleport to="body">` mà test lại tìm text trong `wrapper.text()`.
3. **AU3 (Bug sản phẩm — Admin Frontend):** `admin/src/api/dashboard.ts` (và `DashboardView.vue`) tính doanh thu theo `orderStatus === 'DELIVERED' || paymentStatus === 'PAID'`, cộng nhầm đơn `CANCELLED` nếu còn `paymentStatus === 'PAID'`.
