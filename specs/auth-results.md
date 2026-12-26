# AUTH — Kết quả kiểm thử local

Mốc 0f2f8eb và các file test trong workspace. [46 ca gốc](authentication-test-cases.md). Chưa sửa nghiệp vụ. **Chưa đạt tiêu chí P0** do SES-04.

| Lớp | Đạt | Không đạt | Phạm vi |
|---|---:|---:|---|
| [Spring AUTH](../backend/src/test/java/com/project/techstore/auth/AuthFlowTest.java) | 50 | 4 | Toàn package auth, gồm MockMvc qua Security, AuthService và UserService thật, repository giả |
| [Vitest frontend](../frontend/src/components/auth/__tests__/AuthSession.spec.ts) | 24 | 1 | AuthSession, AuthModal, auth store, API client |
| [Playwright](../e2e/tests/auth-flows.spec.ts) | 36 | 16 | 26 kịch bản × 2 cấu hình Chromium, gồm hai smoke đã có. 8 kịch bản lỗi trên cả hai cấu hình |
| Tổng lượt | 110 | 21 | 131 lượt, có test tham số hóa và kiểm tra cùng quy tắc ở nhiều tầng |

[Playwright HTML](../e2e/playwright-report-video/index.html) · [Gradle HTML](../backend/build/reports/tests/test/index.html). Chỉ có tại máy đã chạy. Có video trong cả 52 kết quả trình duyệt, 54 file do ADM-06 mở hai trang. 16 lượt lỗi có ảnh và trace. Không chia sẻ file thô vì có thể chứa dữ liệu form. Không dùng tài khoản thật.

## 9 nhóm phát hiện cần xử lý

| Ưu tiên | Ca | Cách tái hiện và thực tế | Tiêu chí retest |
|---|---|---|---|
| P0 | SES-04 | Đăng nhập bằng fixture A, khóa tài khoản rồi gọi me và refresh. Me trả 401 nhưng refresh vẫn trả 200. Không có bằng chứng truy cập được hồ sơ khi khóa. | Từ chối refresh theo D5, không cấp phiên mới. Sau mở khóa đăng nhập lại vẫn đúng vai trò |
| P1 | REG-08, REG-10 | Đăng ký có số điện thoại. Request trình duyệt thiếu phone. MockMvc nhận phoneNumber, đăng ký 201 rồi GET me trả phone null. Gửi phone trực tiếp lưu đúng trong repository giả | Chuẩn hóa khoảng trắng, gửi đúng trường và đối chiếu lại hồ sơ |
| P1 | REG-09 | Cả UI và API chấp nhận dấu gạch đứng thay chữ số đầu mạng. API trả 201 | UI chặn, API 400 |
| P1 | REG-05, REG-06 | UI báo tối đa 50 khi nhập 100. API nhận 100, nhận cả tên một chữ có khoảng trắng đệm | Đồng bộ 2–100 sau trim |
| P1 | REG-07 | UI gửi request với 33 ký tự, API độc lập chặn 400 | UI chặn trước khi gửi, 6 và 32 vẫn hợp lệ |
| P1 | LOG-01 | Trình duyệt mới mở modal đã có giá trị mẫu. Test Vitest cũ còn yêu cầu email mẫu | Xóa mặc định, sửa test cũ cùng lúc với nghiệp vụ |
| P1 | SES-05 | 401 khi tải me lúc reload đã xóa phiên. Riêng 401 khi gọi API đơn hàng trong phiên đang mở vẫn giữ refresh token và Pinia còn user | Xử lý nhất quán với API riêng tư, không giữ giao diện đã đăng nhập sau khi hết phiên |
| P1 | SES-06 | Gián đoạn me một lần khi reload. Khôi phục kết nối rồi reload vẫn mất phiên | Tách lỗi mạng khỏi 401, ẩn dữ liệu chưa xác minh và cho thử lại |
| P1 | ADM-03 | Đăng nhập admin thành công, mở thẳng /login trong cùng context. Ứng dụng ở lại login dù có phiên hợp lệ | Tải và xác nhận hồ sơ trước khi quyết định chuyển trang |

## Đối chiếu các ca còn lại

Các dòng ghi đạt chỉ áp dụng cho phần đã chạy. Không suy ra toàn bộ 46 ca đã được xác minh xuyên hệ thống.

| Ca | Bằng chứng và giới hạn |
|---|---|
| REG-01–04, REG-11–12 | Đạt luồng đăng ký, email trùng và chuẩn hóa, validation, checkbox, khóa nút khi chờ. UI giả lập phản hồi, API chạy riêng |
| LOG-02–08, LOG-10–11 | Đạt xác thực fixture, từ chối thông tin sai và tài khoản khóa, kiểm tra form, thử lại sau lỗi, hỗ trợ và logout. Không kiểm hết mọi biến thể từng trường trên cả hai UI |
| LOG-09 | Vitest đạt hai nhánh callback chạy một lần và hủy thao tác trước khi mở lại |
| GGL-01–09 | Đạt với Google giả lập, gồm consent, provider subject, email, mã một lần, mã hết hạn, chặn người dùng khóa và callback. Chưa chạy với Google thật |
| SES-01–03 | Đạt me và refresh với phiên hợp lệ, trống, hết hạn. Không kết luận về thu hồi token cũ |
| SES-07 | Đạt đổi danh tính và hồ sơ, header ở cart và wishlist. Chưa đối chiếu hai bộ giỏ và wishlist có sản phẩm khác nhau |
| ADM-01–02, ADM-04–05 | Đạt điều hướng khách, từ chối USER, quyền danh sách qua MockMvc, thoát phiên khi admin nhận 401 |
| ADM-06 | Đạt chiều logout storefront, admin còn phiên. Chưa chạy chiều ngược |
| ADM-07 | API admin mở khóa qua MockMvc và đăng nhập lại đúng USER. Chưa thao tác mở khóa bằng UI admin với DB riêng |

## Chạy lại

- Trong e2e dùng npm run test:video -- --workers=3 rồi npm run report:video. Cần hai web local ở cổng 3000 và 3001. Các test mới chặn request API và mô phỏng theo từng ca.
- Trong frontend dùng npm test -- AuthSession AuthModal auth.spec client.spec.
- Trong backend dùng Gradle 8.10 với JDK 21 và tham số test --tests "com.project.techstore.auth.*".
- Suite hiện có test đỏ chủ đích theo kỳ vọng đã duyệt. Chưa đưa lên CI. TypeScript của bộ Playwright mới đạt. Vue typecheck toàn frontend còn lỗi ngoài các file mới, gồm AuthModal.vue và ProductCard.spec.ts.
