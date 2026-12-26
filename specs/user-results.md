# USER — Kết quả kiểm thử local

Mốc `6244e74` trên branch `fixbug/user-profile-and-address-module`. [24 ca gốc](user-test-cases.md). Đã xử lý toàn bộ 4 nhóm phát hiện (2 P0, 2 P1) và chạy regression đầy đủ cho cả `USER` và `AUTH`. **Đã đạt tiêu chí P0**.

| Lớp | Đạt | Không đạt | Phạm vi |
|---|---:|---:|---|
| [Spring USER](../backend/src/test/java/com/project/techstore/user/UserFlowTest.java) | 43 | 0 | `AddressServiceTest` (7), `UserControllerTest` (10), `UserServiceTest` (9), `UserFlowTest` (17) |
| [Spring AUTH (regression)](../backend/src/test/java/com/project/techstore/auth/AuthFlowTest.java) | 59 | 0 | `com.project.techstore.auth.*` |
| [Vitest frontend](../frontend/src/views/__tests__/UserProfileAndCart.spec.ts) | 139 | 0 | Toàn bộ 26/26 file test frontend, gồm `UserProfileAndCart`, `ProfileView`, `CartView`, `client.spec` |
| [Playwright E2E](../e2e/tests/user-flows.spec.ts) | 66 | 0 | `user-flows.spec.ts` (6) + `auth-flows.spec.ts` (60) × 2 cấu hình Chromium (`desktop` và `mobile`), chạy trên container Docker đã rebuild (`frontend`, `backend`) |
| Tổng lượt | 307 | 0 | Không còn test lỗi ở cả 3 tầng |

## 4 nhóm phát hiện đã xử lý

| Bug | Ưu tiên | Ca | Trạng thái | Commit | Nội dung xử lý |
|---|---|---|---|---|---|
| **BUG-01** | **P0** | `USR-09` (`U1`) | Đã đạt | `44c13a0` | Loại trừ `/users/change-password` khỏi auto-logout 401 trong `frontend/src/api/client.ts` |
| **BUG-02** | **P0** | `USR-18` (`U3`) | Đã đạt | `2ab0af1` | Tự động nâng địa chỉ mới nhất còn lại làm mặc định khi xóa địa chỉ mặc định |
| **BUG-03** | **P1** | `USR-06` (`U2`) | Đã đạt | `853dc17` | Cho phép xóa SĐT bằng chuỗi rỗng `""` (DTO `@Pattern`, `UserService.updateProfile`, `ProfileView.vue`) |
| **BUG-04** | **P1** | `USR-24` (`U5`) | Đã đạt | `6244e74` | `CartView.vue` đọc `user.phone \|\| user.phoneNumber` khi khởi tạo/thêm địa chỉ mới |

## Chạy lại

- Trong `backend/` dùng JDK 21: `.\gradlew.bat test --tests "com.project.techstore.user.*" --tests "com.project.techstore.auth.*"`.
- Trong `frontend/`: `npm test`.
- Trong `e2e/`: `npx playwright test tests/user-flows.spec.ts tests/auth-flows.spec.ts --workers=3`.
