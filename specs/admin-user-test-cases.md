# ADM-USER — Dashboard & Quản trị người dùng

**Trạng thái: bản đề xuất để duyệt, chưa chạy bộ ca dưới đây.** Branch `fixbug/admin-user-module` (tách từ `develop`). [Kế hoạch tổng thể](master-test-plan.md) · [API](api-inventory.md).

## Cách đọc và chuẩn bị

- P0 chặn phát hành nếu sai phân quyền admin, admin tự khóa/tự hạ quyền được chính mình, tài khoản bị khóa vẫn dùng được phiên đang mở hoặc đăng nhập lại, hoặc số liệu dashboard lệch so với trạng thái đơn hàng.
- Phạm vi & nguồn quy tắc:
  - Backend: [UserController](../backend/src/main/java/com/project/techstore/user/controller/UserController.java) (`GET /api/v1/users/admin`, `PATCH /api/v1/users/admin/{id}`), [UserService](../backend/src/main/java/com/project/techstore/user/service/UserService.java) (`getAllUsersForAdmin`, `updateUserByAdmin`), [JwtAuthenticationFilter](../backend/src/main/java/com/project/techstore/auth/security/JwtAuthenticationFilter.java), [AuthService](../backend/src/main/java/com/project/techstore/auth/service/AuthService.java) (`login`, `refreshToken`, `ensureUserCanLogin`), [User](../backend/src/main/java/com/project/techstore/user/entity/User.java) (`isEnabled`, `isAccountNonLocked`).
  - Admin Frontend: [DashboardView](../admin/src/views/DashboardView.vue), [dashboard.ts](../admin/src/api/dashboard.ts), [UserListView](../admin/src/views/users/UserListView.vue), [users.ts](../admin/src/api/users.ts), [ConfirmModal](../admin/src/components/common/ConfirmModal.vue), [UserListView.spec.ts](../admin/src/views/__tests__/UserListView.spec.ts), [DashboardView.spec.ts](../admin/src/views/__tests__/DashboardView.spec.ts).
  - Storefront Frontend: [client.ts](../frontend/src/api/client.ts) (xử lý `401` khi phiên đang mở bị khóa).

## 1. Phân quyền & API Quản lý người dùng

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| ADMU-01 | P0 | Spring MockMvc | Khách chưa đăng nhập, user `USER`, và `STAFF` gọi `GET /api/v1/users/admin` và `PATCH /api/v1/users/admin/{id}` | Chưa đăng nhập trả `401`; `USER` và `STAFF` trả `403`, không rò rỉ dữ liệu người dùng và không sửa được bản ghi |
| ADMU-02 | P0 | Spring MockMvc | Admin gọi `GET /api/v1/users/admin` với `keyword` (họ tên, email, SĐT không phân biệt hoa thường), lọc kết hợp `role` (`USER`/`STAFF`/`ADMIN`) và `status` (`ACTIVE`/`BLOCKED`/`INACTIVE`), biên `page < 0` / `size > 100` | Trả đúng danh sách phân trang theo `createdAt DESC`; `page < 0` chuẩn hóa về `0`; `size > 100` giới hạn `100` |
| ADMU-03 | P0 | Spring MockMvc | Admin gọi `PATCH /api/v1/users/admin/{id}` để khóa (`BLOCKED`), mở khóa (`ACTIVE`), đổi vai trò (`USER` ↔ `STAFF`/`ADMIN`); thử request rỗng (`role == null && status == null`) và ID không tồn tại | Cập nhật hợp lệ trả `200` với trạng thái/vai trò mới; request rỗng trả `400`; ID không tồn tại trả `404` |
| ADMU-04 | P0 | Spring MockMvc | Admin tự gọi `PATCH /api/v1/users/admin/{selfId}` với `status = BLOCKED`/`INACTIVE` hoặc `role = USER`/`STAFF` | Bị từ chối `400` ("Không thể tự khóa..." / "Không thể tự hạ quyền..."), tài khoản admin giữ nguyên `ACTIVE` và `ADMIN` |

## 2. Hiệu lực khóa tài khoản & phiên đang mở

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| ADMU-05 | P0 | Spring MockMvc + Security Filter | Khách đang có Access Token & Refresh Token hợp lệ; Admin chuyển khách sang `BLOCKED`; khách thử gọi `GET /api/v1/users/profile` bằng token cũ, gọi `POST /api/v1/auth/refresh`, gọi `POST /api/v1/auth/login`; sau đó Admin mở khóa về `ACTIVE` và khách đăng nhập/gọi API lại | Khi `BLOCKED`: gọi `/profile` bị chặn `401`; `/refresh` bị từ chối `403`; `/login` bị từ chối `403`. Khi mở khóa `ACTIVE`: đăng nhập và gọi `/profile` thành công `200` |
| ADMU-06 | P0 | Spring MockMvc | Tài khoản có `status = INACTIVE` thử gọi `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh`, và gọi API bảo vệ qua `JwtAuthenticationFilter` (AU1) | Nhất quán với `User.isEnabled() == false`: bị chặn ở cả `login`, `refreshToken` và `JwtAuthenticationFilter` |

## 3. Giao diện Admin (`UserListView` & `DashboardView`)

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| ADMU-07 | P0 | Admin Vitest | `UserListView.vue`: hiển thị danh sách, disable nút Khóa và select vai trò ở dòng "Bạn" (self), mở `ConfirmModal` khóa/mở khóa và gọi `updateAdminUser`, lọc/tìm kiếm/đặt lại bộ lọc (AU2) | Hiển thị đúng dữ liệu, bảo vệ self, xác nhận khóa gọi `PATCH /users/admin/{id}` và cập nhật trạng thái trên bảng |
| ADMU-08 | P0 | Admin Vitest | `DashboardView.vue` & `dashboard.ts`: hiển thị KPI (Tổng doanh thu, Tổng đơn, Đơn chờ xác nhận, Sản phẩm hoạt động), chuyển section (`revenue`/`interactions`/`orders`/`all`), lọc thời gian biểu đồ, thử đơn `CANCELLED` mang `paymentStatus = PAID` (AU3) | KPI và biểu đồ hiển thị đúng; cần xác nhận công thức doanh thu không cộng đơn đã `CANCELLED` |

## 4. Kiểm thử tích hợp hai phía Admin ↔ Storefront

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| ADMU-09 | P0 | E2E Playwright | Khách thử nghiệm đang đăng nhập ở Storefront (`3000`); Admin (`3001`) vào `/users`, lọc tìm khách, bấm Khóa và xác nhận; bên Storefront phiên đang mở gọi API bị văng đăng xuất (`401`) và đăng nhập lại bị báo lỗi khóa; Admin bấm Mở khóa → khách đăng nhập lại thành công | Hai ứng dụng đồng bộ tức thì theo trạng thái DB: bị khóa là mất phiên đang mở và không đăng nhập lại được; mở khóa là đăng nhập lại bình thường |

## Rủi ro / nghi ngờ bug phát hiện sớm (cần duyệt trước khi sửa)

| Mã | Điều quan sát được | Đề xuất xử lý |
|---|---|---|
| AU1 | `User.isEnabled()` trả `status == UserStatus.ACTIVE` (nên `JwtAuthenticationFilter` chặn cả `BLOCKED` lẫn `INACTIVE`), **nhưng** `AuthService.ensureUserCanLogin` và `AuthService.login` hiện chỉ kiểm tra `status == UserStatus.BLOCKED`. Tài khoản `INACTIVE` vẫn có thể đăng nhập và refresh token dù không gọi được API bảo vệ. | Kiểm tra thống nhất: trong `AuthService.login` và `ensureUserCanLogin`, từ chối cả `INACTIVE` (hoặc mọi `status != ACTIVE`) với thông báo phù hợp. |
| AU2 | `ConfirmModal.vue` dùng `<Teleport to="body">`, nên `UserListView.spec.ts` hiện được ghi nhận lỗi sẵn từ `master-test-plan.md` khi tìm text `'Khóa tài khoản người dùng?'` trong `wrapper.text()`. | Xác minh ở bước baseline: lỗi do test (teleport ra `document.body`) chứ không phải lỗi sản phẩm; sửa spec bằng `stub: { Teleport: true }` hoặc query `document.body`. |
| AU3 | `admin/src/api/dashboard.ts` và `DashboardView.vue` tính doanh thu với điều kiện `ord.orderStatus === 'DELIVERED' || ord.paymentStatus === 'PAID'`. Nếu có đơn `CANCELLED` còn giữ `paymentStatus === 'PAID'` thì doanh thu có thể bị cộng nhầm. | Kiểm chứng ở bước baseline; nếu xác nhận là edge case thực tế thì loại trừ `orderStatus === 'CANCELLED'` khỏi công thức doanh thu. |
