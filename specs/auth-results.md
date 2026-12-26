# AUTH — Kết quả kiểm thử local

Mốc `4e588f1` trên branch `fixbug/authentication-and-authorization-module`. [46 ca gốc](authentication-test-cases.md). Đã xử lý toàn bộ 9 nhóm phát hiện (1 P0, 8 P1) và chạy regression đầy đủ. **Đã đạt tiêu chí P0**.

| Lớp | Đạt | Không đạt | Phạm vi |
|---|---:|---:|---|
| [Spring AUTH](../backend/src/test/java/com/project/techstore/auth/AuthFlowTest.java) | 59 | 0 | Toàn package `com.project.techstore.auth.*`: `AuthControllerTest` (5), `AuthFlowTest` (42), `AuthServiceTest` (6), `JwtServiceTest` (2), `OAuthLoginCodeServiceTest` (2), `UserDetailsServiceImplTest` (2) |
| [Vitest frontend](../frontend/src/components/auth/__tests__/AuthSession.spec.ts) | 136 | 0 | Toàn bộ 25/25 file test frontend, gồm `AuthSession`, `AuthModal`, `auth.spec`, `client.spec`, `App.spec` |
| [Vitest admin auth/router](../admin/src/router/__tests__/router.spec.ts) | 7 | 0 | `admin/src/stores/__tests__/auth.spec.ts` (4), `admin/src/router/__tests__/router.spec.ts` (3). *Ghi chú: `UserListView.spec.ts` fail từ trước, ngoài phạm vi auth* |
| [Playwright E2E](../e2e/tests/auth-flows.spec.ts) | 64 | 0 | Toàn bộ kịch bản × 2 cấu hình Chromium (`desktop` và `mobile`), chạy trên container Docker đã rebuild (`frontend`, `admin`, `backend`) |
| Tổng lượt | 266 | 0 | Không còn test lỗi ở cả 3 tầng sau khi fix |

Không dùng tài khoản thật. [Playwright HTML](../e2e/playwright-report-video/index.html) · [Gradle HTML](../backend/build/reports/tests/test/index.html) chỉ có tại máy đã chạy.

## 9 nhóm phát hiện đã xử lý

| Ưu tiên | Ca | Trạng thái | Commit | Nội dung xử lý |
|---|---|---|---|---|
| P0 | SES-04 | Đã đạt | `07ec06c` | Từ chối refresh token cho tài khoản bị khóa |
| P1 | REG-08, REG-10 | Đã đạt | `c77e9f1` | Lưu số điện thoại khi đăng ký và hỗ trợ `phoneNumber` |
| P1 | REG-09 | Đã đạt | `328b1cc` | Chặn đầu số điện thoại không hợp lệ ở đăng ký, hồ sơ và địa chỉ |
| P1 | REG-05, REG-06 | Đã đạt | `608c622` | Đồng bộ validate họ tên sau trim (2–100 ký tự) |
| P1 | REG-07 | Đã đạt | `7fcda13` | Chặn mật khẩu đăng ký ngoài khoảng 6–32 ký tự |
| P1 | LOG-01 | Đã đạt | `6d205b9` | Xóa thông tin đăng nhập mặc định và reset form khi đóng modal |
| P1 | SES-05 | Đã đạt | `6abf6b1` | Xóa đầy đủ token, `refreshToken`, `user` và state riêng tư khi API riêng tư trả 401 |
| P1 | SES-06 | Đã đạt | `4c42931` | Tách lỗi mạng khỏi 401/403 khi tải hồ sơ, giữ phiên, ẩn dữ liệu chưa xác minh và cho thử lại |
| P1 | ADM-03 | Đã đạt | `1a502e6` | Xác nhận hồ sơ admin trước khi quyết định hiển thị hay chuyển hướng khỏi `/login` |

Ngoài ra, commit `4e588f1` cập nhật assertion `LOG-08` trong Playwright (`auth-flows.spec.ts`) để khớp thông báo lỗi kết nối mới từ `SES-06`.

## Đối chiếu các ca còn lại

Các dòng ghi đạt chỉ áp dụng cho phần đã chạy. Không suy ra toàn bộ 46 ca đã được xác minh xuyên hệ thống với provider thật.

| Ca | Bằng chứng và giới hạn |
|---|---|
| REG-01–04, REG-11–12 | Đạt luồng đăng ký, email trùng và chuẩn hóa, validation, checkbox, khóa nút khi chờ. UI giả lập phản hồi, API chạy riêng |
| LOG-02–08, LOG-10–11 | Đạt xác thực fixture, từ chối thông tin sai và tài khoản khóa, kiểm tra form, thử lại sau lỗi kết nối, hỗ trợ và logout |
| LOG-09 | Vitest đạt hai nhánh callback chạy một lần và hủy thao tác trước khi mở lại |
| GGL-01–09 | Đạt với Google giả lập, gồm consent, provider subject, email, mã một lần, mã hết hạn, chặn người dùng khóa và callback. Chưa chạy với Google thật |
| SES-01–03 | Đạt `me` và `refresh` với phiên hợp lệ, trống, hết hạn. Không kết luận về thu hồi token cũ |
| SES-07 | Đạt đổi danh tính và hồ sơ, header ở cart và wishlist. Chưa đối chiếu hai bộ giỏ và wishlist có sản phẩm khác nhau |
| ADM-01–02, ADM-04–05 | Đạt điều hướng khách, từ chối USER, quyền danh sách qua MockMvc, thoát phiên khi admin nhận 401 |
| ADM-06 | Đạt chiều logout storefront, admin còn phiên. Chưa chạy chiều ngược |
| ADM-07 | API admin mở khóa qua MockMvc và đăng nhập lại đúng USER. Chưa thao tác mở khóa bằng UI admin với DB riêng |

## Chạy lại

- Trong `e2e/` dùng `npx playwright test --workers=3` (hoặc `npm run test:video -- --workers=3` rồi `npm run report:video`). Cần `frontend` ở cổng 3000 và `admin` ở cổng 3001 (đã rebuild Docker trước khi chạy).
- Trong `frontend/` dùng `npm test`.
- Trong `admin/` dùng `npm test -- src/router/__tests__/router.spec.ts src/stores/__tests__/auth.spec.ts`.
- Trong `backend/` dùng JDK 21 với `.\gradlew.bat test --tests "com.project.techstore.auth.*"`.
- Bộ test Auth ở cả 3 tầng hiện đều xanh (0 fail).
