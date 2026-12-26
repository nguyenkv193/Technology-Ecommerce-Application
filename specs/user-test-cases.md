# USER — Hồ sơ cá nhân, đổi mật khẩu và sổ địa chỉ

**Trạng thái: bản đề xuất để duyệt, chưa chạy bộ ca dưới đây.** Mốc source `536d213` trên branch `fixbug/user-profile-and-address-module`. [Kế hoạch tổng thể](master-test-plan.md) · [API](api-inventory.md).

## Cách đọc và chuẩn bị

- P0 chặn phát hành nếu sai quyền, rò rỉ dữ liệu giữa tài khoản hoặc làm mất phiên/sai địa chỉ giao hàng. P1 luồng chính và tính nhất quán. P2 tiện ích. UI là Playwright, API là kiểm thử hợp đồng MockMvc, Unit là Vitest/JUnit với dữ liệu giả.
- Mặc định dùng tài khoản thử A và B đều là `USER` hoạt động, G là tài khoản chỉ đăng nhập Google (chưa có mật khẩu local). API nằm dưới `/api/v1/users`.
- Không dùng mật khẩu thật, tài khoản thật hay địa chỉ thật. Không ghi token hoặc mật khẩu vào báo cáo.
- **U1–U5** là các phát hiện khi khảo sát mã nguồn và đề xuất nghiệp vụ cần duyệt trước khi chốt assertion đánh trượt.

## 1. Hồ sơ cá nhân

Nguồn [ProfileView](../frontend/src/views/ProfileView.vue), [UserController](../backend/src/main/java/com/project/techstore/user/controller/UserController.java), [UserService](../backend/src/main/java/com/project/techstore/user/service/UserService.java), [UserProfileUpdateRequest](../backend/src/main/java/com/project/techstore/user/dto/UserProfileUpdateRequest.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| USR-01 | P0 | API | Khách chưa đăng nhập gọi `GET /profile`, `PUT /profile`, `POST /change-password`, `GET /me/points-history` và các endpoint `/addresses` | Tất cả trả 401, không trả hoặc sửa dữ liệu |
| USR-02 | P1 | UI + API | A xem hồ sơ sau đăng nhập và sau reload | Hiển thị đúng tên, email (readonly), SĐT, vai trò, điểm thưởng; không trả mật khẩu |
| USR-03 | P1 | UI + API | A sửa họ tên có khoảng trắng hai đầu và SĐT hợp lệ (`0` hoặc `+84`, đầu `3/5/7/8/9`), reload trang | 200, trim họ tên, lưu đúng DB, header và form vẫn hiển thị giá trị mới |
| USR-04 | P1 | UI + API | Nhập họ tên `""`, `"   "`, 1 ký tự (`" A "`), 101 ký tự | UI báo lỗi và không gửi request; API độc lập trả 400 |
| USR-05 | P1 | UI + API | Nhập SĐT sai (`123`, `0212345678`, `031234567`, `03a2345678`, `0\|12345678`) | UI chặn và báo sai định dạng; API độc lập trả 400 |
| USR-06 | P1 | UI + API | A xóa trắng SĐT rồi lưu (U2) | Không làm lỗi 400 ngoài ý muốn; thống nhất hành vi xóa SĐT giữa UI và API |
| USR-07 | P1 | UI + API | A tải ảnh đại diện hợp lệ rồi bấm xóa ảnh | Lưu đúng URL/Data URL; khi gửi `avatarUrl: ""`, API xóa về `null` và UI quay về chữ cái đầu |

## 2. Đổi mật khẩu

Nguồn [ProfileView](../frontend/src/views/ProfileView.vue), [UserService](../backend/src/main/java/com/project/techstore/user/service/UserService.java), [ChangePasswordRequest](../backend/src/main/java/com/project/techstore/user/dto/ChangePasswordRequest.java), [client.ts](../frontend/src/api/client.ts).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| USR-08 | P0 | UI + API | A nhập đúng mật khẩu hiện tại, mật khẩu mới hợp lệ (6–32 ký tự) và xác nhận khớp | 200, xóa trắng form, thông báo thành công; đăng nhập lại bằng mật khẩu cũ thất bại và mật khẩu mới thành công |
| USR-09 | P0 | UI + API | A nhập **sai mật khẩu hiện tại** khi đổi mật khẩu (U1) | Báo lỗi mật khẩu hiện tại không chính xác, **không tự động đăng xuất** hoặc xóa phiên làm việc của A |
| USR-10 | P1 | UI + API | Bỏ trống mật khẩu hiện tại, mật khẩu mới 5 hoặc 33 ký tự, xác nhận không khớp | UI chặn trước khi gửi request; API độc lập trả 400 |
| USR-11 | P1 | API + UI | Đổi mật khẩu mới trùng mật khẩu cũ | API trả 400 `INVALID_REQUEST`, giữ nguyên mật khẩu cũ, phiên làm việc còn nguyên |
| USR-12 | P1 | API | G (tài khoản chỉ Google, `password == null`) gọi đổi mật khẩu | Từ chối cấp đổi mật khẩu, không ném lỗi 500, không tạo mật khẩu ngẫu nhiên |

## 3. Sổ địa chỉ

Nguồn [ProfileView](../frontend/src/views/ProfileView.vue), [AddressService](../backend/src/main/java/com/project/techstore/user/service/AddressService.java), [AddressRepository](../backend/src/main/java/com/project/techstore/user/repository/AddressRepository.java), [AddressRequest](../backend/src/main/java/com/project/techstore/user/dto/AddressRequest.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| USR-13 | P0 | UI + API | A chưa có địa chỉ, tạo địa chỉ đầu tiên với `isDefault: false` | 201, backend tự động đặt `isDefault: true` cho địa chỉ đầu tiên |
| USR-14 | P0 | UI + API | A thêm địa chỉ thứ 2 với `isDefault: true`, sau đó reload | Địa chỉ thứ 2 là mặc định, địa chỉ cũ chuyển `false`, **không tồn tại 2 địa chỉ mặc định** |
| USR-15 | P0 | UI + API | A chuyển mặc định giữa các địa chỉ bằng `PATCH /addresses/{id}/default` | Chỉ đúng địa chỉ được chọn là `true`, địa chỉ đứng đầu danh sách sau reload |
| USR-16 | P1 | UI + API | A sửa địa chỉ (tên, SĐT, Tỉnh/Quận/Phường, địa chỉ chi tiết) | 200, lưu đúng giá trị mới sau khi trim; `fullAddress` ghép đúng thứ tự |
| USR-17 | P1 | UI + API | Bỏ trống tên/chi tiết/Tỉnh/Quận/Phường hoặc nhập SĐT sai khi thêm/sửa địa chỉ | UI chặn gửi; API độc lập trả 400 |
| USR-18 | P0 | UI + API | A xóa địa chỉ đang là mặc định khi vẫn còn địa chỉ khác (U3) | Xóa thành công và đảm bảo chính sách mặc định rõ ràng (không âm thầm mất địa chỉ mặc định) |
| USR-19 | P0 | API | A thử `PUT`, `DELETE`, `PATCH /default` lên địa chỉ thuộc sở hữu của B | Từ chối (404 `RESOURCE_NOT_FOUND`), dữ liệu của B không thay đổi |
| USR-20 | P0 | UI + API | A đăng xuất, B đăng nhập trên cùng trình duyệt và mở `/profile` | Chỉ hiển thị hồ sơ, lịch sử điểm và sổ địa chỉ của B, không dính dữ liệu A |
| USR-21 | P2 | UI + API | A mở sửa địa chỉ đang mặc định rồi bỏ tick mặc định (U4) | Hành vi nhất quán với backend (hoặc ẩn/disable bỏ tick khi chỉ còn 1 địa chỉ mặc định) |

## 4. Đồng bộ với Checkout

Nguồn [CartView](../frontend/src/views/CartView.vue), [ProfileView](../frontend/src/views/ProfileView.vue).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| USR-22 | P0 | UI | A đã có 2 địa chỉ (1 mặc định), mở `/cart` | Tự động chọn đúng địa chỉ mặc định của A và điền sẵn tên, SĐT, địa chỉ giao hàng |
| USR-23 | P1 | UI | A đổi địa chỉ mặc định hoặc sửa địa chỉ ở `/profile`, quay lại `/cart` | `/cart` hiển thị và chọn đúng địa chỉ mới nhất |
| USR-24 | P1 | UI | A đã có `user.phone` (không có `user.phoneNumber`), mở `/cart` và chọn "+ Giao đến địa chỉ mới khác" (U5) | Form tự điền đúng SĐT từ `user.phone`, không bị trống |

## Quyết định nghiệp vụ đề xuất

| Mã | Điều quan sát được | Đề xuất để duyệt |
|---|---|---|
| U1 | `UserService.changePassword` trả `ErrorCode.INVALID_CREDENTIALS` (HTTP **401**) khi sai mật khẩu hiện tại, trong khi interceptor [client.ts](../frontend/src/api/client.ts) tự động **xóa sạch session & logout** với mọi 401 trừ `/auth/login`. | Loại trừ `/users/change-password` khỏi auto-logout (hoặc trả mã lỗi 400 phù hợp) để nhập sai mật khẩu hiện tại không làm văng user khỏi phiên. |
| U2 | `ProfileView.vue` gửi `phone: undefined` khi user xóa trắng SĐT; `UserService.updateProfile` bỏ qua khi `request.getPhone() == null` nên **không xóa được SĐT cũ**. | Cho phép xóa SĐT bằng chuỗi rỗng (hoặc làm rõ chỉ cho cập nhật khi có nhập) và đồng bộ giữa UI và API. |
| U3 | `AddressService.deleteAddress` xóa trực tiếp địa chỉ mặc định mà **không tự chọn địa chỉ khác làm mặc định**, dẫn tới user vẫn còn địa chỉ nhưng 0 địa chỉ mặc định. | Sau khi xóa địa chỉ mặc định, tự động đặt địa chỉ mới nhất còn lại làm mặc định (nếu có). |
| U4 | `AddressService.updateAddress` chỉ xử lý khi `isDefault == true`, **không hạ cờ** khi gửi `isDefault == false`. | Thống nhất UI không cho bỏ tick trực tiếp (chỉ đổi mặc định bằng nút "Đặt mặc định" ở địa chỉ khác) để tránh hiểu nhầm. |
| U5 | `CartView.vue` (dòng 522, 599) đọc `authStore.user.phoneNumber` thay vì `authStore.user.phone || authStore.user.phoneNumber` như `ProfileView.vue`. | Đọc `user.phone || user.phoneNumber` nhất quán ở `CartView.vue`. |

## Thứ tự thực thi sau khi duyệt

1. Bổ sung unit/MockMvc test cho `UserService`, `AddressService`, `UserController` (đặc biệt `USR-01`, `USR-09`, `USR-18`, `USR-19`).
2. Bổ sung Vitest cho `ProfileView.vue`, `CartView.vue` và `client.ts` (kiểm tra `U1`, `U5`).
3. Thêm bộ E2E Playwright `e2e/tests/user-flows.spec.ts` chạy trên cả desktop và mobile.
4. Ghi nhận kết quả baseline vào `specs/user-results.md`, rồi fix từng bug theo thứ tự ưu tiên P0 → P1.
