# USER — Kết quả kiểm thử local (baseline)

Mốc `536d213` trên branch `fixbug/user-profile-and-address-module`. [24 ca gốc](user-test-cases.md). Chưa sửa nghiệp vụ. **Chưa đạt tiêu chí P0** do `U1` (`USR-09`) và `U3` (`USR-18`).

| Lớp | Đạt | Không đạt | Phạm vi |
|---|---:|---:|---|
| [Spring USER](../backend/src/test/java/com/project/techstore/user/UserFlowTest.java) | 41 | 2 | `AddressServiceTest` (7), `UserControllerTest` (10), `UserServiceTest` (9), `UserFlowTest` (17: 15 đạt, 2 lỗi chủ đích) |
| [Vitest frontend](../frontend/src/views/__tests__/UserProfileAndCart.spec.ts) | 11 | 3 | `ProfileView.spec.ts` (7), `CartView.spec.ts` (4), `UserProfileAndCart.spec.ts` (3: 3 lỗi chủ đích) |
| [Playwright E2E](../e2e/tests/user-flows.spec.ts) | 2 | 4 | 3 kịch bản × 2 cấu hình Chromium (`desktop` và `mobile`) |
| Tổng lượt | 54 | 9 | 63 lượt, khoanh vùng 4 lỗi thật (`U1`, `U3`, `U2`, `U5`) |

## 4 nhóm phát hiện cần xử lý

| Bug | Ưu tiên | Ca | Thực tế khi tái hiện | Tiêu chí retest |
|---|---|---|---|---|
| **BUG-01** | **P0** | `USR-09` (`U1`) | Nhập sai mật khẩu hiện tại ở `/users/change-password` trả HTTP 401; interceptor `client.ts` xóa sạch token & user và đăng xuất người dùng ngay lập tức. | Hiện đúng thông báo lỗi sai mật khẩu, **giữ nguyên phiên đăng nhập** (token & `auth.user`). |
| **BUG-02** | **P0** | `USR-18` (`U3`) | Xóa địa chỉ đang mặc định khi user vẫn còn địa chỉ khác để lại **0 địa chỉ mặc định**. | Tự động đặt địa chỉ mới nhất còn lại làm mặc định (`isDefault = true`). |
| **BUG-03** | **P1** | `USR-06` (`U2`) | `ProfileView.vue` gửi `phone: undefined` khi xóa trắng; `UserService.updateProfile` bỏ qua khi `phone == null`, DTO `@Pattern` cũng chặn chuỗi rỗng `""`. | Gửi `phone: ""`, backend chấp nhận và xóa `phone` về `null`. |
| **BUG-04** | **P1** | `USR-24` (`U5`) | `CartView.vue` đọc `authStore.user.phoneNumber` thay vì `user.phone \|\| user.phoneNumber`, nên khi chọn "+ Giao đến địa chỉ mới khác" ô SĐT bị trống. | Tự điền đúng SĐT từ `user.phone \|\| user.phoneNumber`. |

## Chạy lại

- Trong `backend/` dùng JDK 21: `.\gradlew.bat test --tests "com.project.techstore.user.*"`.
- Trong `frontend/`: `npm test -- UserProfileAndCart ProfileView CartView`.
- Trong `e2e/`: `npx playwright test tests/user-flows.spec.ts --workers=2`.
