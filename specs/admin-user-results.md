# ADM-USER — Kết quả kiểm thử

Branch: `fixbug/admin-user-module` · Ngày hoàn tất: 2026-12-27 · [Test cases](admin-user-test-cases.md) · [Kế hoạch tổng thể](master-test-plan.md)

## Tổng quan Regression sau khi sửa AU1–AU3

| Tầng | Bộ test | Baseline | Sau khi sửa |
|---|---|---|---|
| Spring MockMvc | `com.project.techstore.user.*` + `com.project.techstore.auth.*` | `AdminUserFlowTest` 5/6 (1 fail AU1) | **108/108 PASS** (`USER` 49/49 gồm `AdminUserFlowTest` 6/6, `AUTH` 59/59) |
| Admin Vitest | Toàn bộ suite `admin` | 1/3 PASS (2 fail: AU2, AU3) | **11/11 file (18/18 test) PASS** |
| Playwright E2E | `e2e/tests/admin-user-flows.spec.ts` (desktop + mobile) | 2/2 PASS (sau khi thu hẹp locator `guestBtn`) | **2/2 PASS** (sau rebuild Docker `backend` + `admin`) |

## Chi tiết từng Test Case

| ID | Mức | Tầng | Baseline | Sau fix | Ghi chú |
|---|---|---|---|---|---|
| ADMU-01 | P0 | Spring MockMvc | PASS | **PASS** | Khách `401`, `USER` và `STAFF` `403` cho cả `GET /users/admin` và `PATCH /users/admin/{id}` |
| ADMU-02 | P0 | Spring MockMvc | PASS | **PASS** | `page=-1` clamp về `0`, `size=200` clamp về `100`, sort `createdAt DESC` |
| ADMU-03 | P0 | Spring MockMvc | PASS | **PASS** | Khóa (`BLOCKED`), mở khóa (`ACTIVE`), đổi role (`USER` → `STAFF`), body rỗng `400`, ID không tồn tại `404` |
| ADMU-04 | P0 | Spring MockMvc | PASS | **PASS** | Admin không thể tự set `BLOCKED`/`INACTIVE` hoặc tự hạ quyền `USER`/`STAFF` (`400`) |
| ADMU-05 | P0 | Spring MockMvc | PASS | **PASS** | Khi `BLOCKED`: token cũ `/profile` trả `401`, `/refresh` trả `403`, `/login` trả `403`; mở khóa `ACTIVE` dùng lại `200` |
| ADMU-06 | P0 | Spring MockMvc | FAIL (AU1) | **PASS** | Fix `f6766fd`: `AuthService.login` và `ensureUserCanLogin` chặn `INACTIVE` nhất quán với `JwtAuthenticationFilter` |
| ADMU-07 | P0 | Admin Vitest | FAIL (AU2) | **PASS** | Fix `ac220dd`: stub `Teleport: true` trong `UserListView.spec.ts` để kiểm chứng `ConfirmModal` |
| ADMU-08 | P0 | Admin Vitest | FAIL (AU3) | **PASS** | Fix `a528578`: loại trừ `orderStatus === 'CANCELLED'` bằng helper `isRevenueOrder` ở `dashboard.ts` & `DashboardView.vue` |
| ADMU-09 | P0 | E2E Playwright | PASS | **PASS** | Desktop & Mobile: khóa ở Admin (`3001`) làm văng phiên Storefront (`3000`) & chặn đăng nhập lại; mở khóa đăng nhập lại thành công |

## Các commit đã thực hiện

- `ecc14f2` — `test(admin-user): add ADM-USER baseline test suite and results`
- `f6766fd` — `fix(admin-user): reject inactive accounts on login and token refresh` (AU1)
- `ac220dd` — `test(admin-user): stub Teleport in UserListView spec to verify ConfirmModal` (AU2)
- `a528578` — `fix(admin-user): exclude cancelled orders from dashboard revenue metrics` (AU3)
