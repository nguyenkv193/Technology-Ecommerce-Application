# AUTH — Đăng ký, đăng nhập, phiên và phân quyền

**Trạng thái: bản đề xuất để duyệt, chưa chạy bộ ca dưới đây.** Mốc source 0f2f8eb. Giữ nguyên [hai kịch bản smoke](authentication.md) đã chạy trên desktop và mobile. Kết quả smoke không chứng minh đăng nhập thành công. [Kế hoạch tổng thể](master-test-plan.md) · [API](api-inventory.md).

## Cách đọc và chuẩn bị

- P0 chặn phát hành nếu vi phạm quyền hoặc sai danh tính. P1 luồng chính và tính nhất quán. P2 tiện ích. UI là Playwright, API là kiểm thử hợp đồng, Unit là Vitest/JUnit với dữ liệu giả. Mỗi giá trị cách nhau bằng dấu chấm phẩy trong cột dữ liệu là một lượt độc lập khi kiểm thử biên.
- Mặc định khách mới, trình duyệt sạch, local 3000 hoặc admin 3001. API dưới /api/v1, các đường dẫn ngắn register, login, me, refresh và oauth2/exchange thuộc /auth. Trừ GET me, các thao tác auth là POST.
- Dùng DB test riêng. A là USER hoạt động với mật khẩu, B là USER bị khóa, G chỉ có Google, M là ADMIN. N là email mới theo từng lượt dùng miền example.com. Mẫu đăng ký hợp lệ gồm N, tên Nguyễn An, mật khẩu thử 12 ký tự, không gửi phone. Không dùng mật khẩu thật hay dữ liệu có sẵn trên máy. Google dùng provider giả, không gọi Google thật.
- Với UI gửi form hợp lệ, đánh dấu đồng ý điều khoản trừ ca kiểm tra điều khoản. Khi bị chặn ở UI, không gửi API. Khi API từ chối, không tạo user hoặc phiên mới. Thành công phải đối chiếu đúng ID và vai trò, không chỉ dựa vào toast. Không ghi token, mật khẩu hay mã OAuth vào báo cáo.
- Mỗi lượt dùng context riêng. Hoàn nguyên tài khoản bị khóa, xóa user và dữ liệu do chính lượt test tạo. Khi thực thi ghi ID, biến thể, môi trường, thực tế, Pass/Fail/Blocked, bằng chứng đã che dữ liệu và mã lỗi. Không gộp kết quả desktop với mobile.
- **D1–D7** là đề xuất cần duyệt, chưa dùng làm điều kiện đánh trượt. Các dòng còn lại dựa trên hợp đồng hiện có hoặc tiêu chí chất lượng nêu trong bảng.

## 1. Đăng ký

Nguồn [AuthModal](../frontend/src/components/auth/AuthModal.vue), [API client](../frontend/src/api/authApi.ts), [RegisterRequest](../backend/src/main/java/com/project/techstore/auth/dto/RegisterRequest.java), [AuthService](../backend/src/main/java/com/project/techstore/auth/service/AuthService.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| REG-01 | P1 | UI + API | Khách chuyển sang đăng ký, gửi mẫu N không có số điện thoại | 201, một USER mới, tự đăng nhập, modal đóng, GET me trả đúng N |
| REG-02 | P1 | API | Đăng ký N viết hoa xen kẽ, tên có khoảng trắng hai đầu | Email lưu chữ thường, tên bỏ khoảng trắng hai đầu |
| REG-03 | P1 | API | Đăng ký lại email A nguyên dạng rồi khác hoa thường | 400 EMAIL_ALREADY_EXISTS, dữ liệu A không đổi |
| REG-04 | P1 | UI + API | Lần lượt bỏ tên, email, mật khẩu, nhập email thiếu @ | UI báo đúng trường, API độc lập trả 400 |
| REG-05 | P1 | UI + API | Tên dài 1, 2, 50, 51, 100, 101 ký tự | UI hiện chấp nhận 2–50, API 2–100. D1 thống nhất biên |
| REG-06 | P1 | API | Tên chỉ chứa khoảng trắng, sau đó tên một chữ có thêm khoảng trắng | Chỉ khoảng trắng trả 400. D1 yêu cầu kiểm tra độ dài sau trim |
| REG-07 | P1 | UI + API | Mật khẩu dài 5, 6, 32, 33 ký tự ASCII | API chỉ nhận 6–32. UI chặn dưới 6, D2 bổ sung chặn trên 32 |
| REG-08 | P1 | UI + API | Nhập số thử dạng 0 hoặc +84 và các đầu 3, 5, 7, 8, 9. Mở hồ sơ sau đăng ký | D3 số đã nhập phải hiển thị đúng sau reload, kiểm tra cả payload và profile |
| REG-09 | P1 | UI + API | Số thiếu hoặc thừa một chữ số, đầu 02, chứa chữ, chứa dấu gạch đứng ở vị trí đầu mạng | Từ chối số sai. D3 kiểm tra riêng ký tự gạch đứng vì biểu thức hiện tại dùng lớp ký tự có dấu phân cách |
| REG-10 | P1 | UI + API | Nhập số hợp lệ có khoảng trắng giữa các nhóm số | D3 gửi số đã bỏ khoảng trắng và lưu đúng, không âm thầm bỏ trường |
| REG-11 | P1 | UI | Gửi mẫu hợp lệ khi chưa chọn điều khoản, sau đó chọn và gửi lại | Lần đầu không tạo tài khoản. Lần sau tạo đúng một user |
| REG-12 | P1 | UI | Giả lập phản hồi chậm, nhấn nút đăng ký hai lần | Chỉ một yêu cầu trong lúc chờ, hết trạng thái bận khi hoàn tất |

## 2. Đăng nhập và đăng xuất trên cửa hàng

Nguồn [Modal](../frontend/src/components/auth/AuthModal.vue), [store](../frontend/src/stores/auth.ts), [Navbar](../frontend/src/components/Navbar.vue), [controller](../backend/src/main/java/com/project/techstore/auth/controller/AuthController.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| LOG-01 | P1 | UI | Mở modal với context mới, tắt autofill, đóng và mở lại | D4 không điền sẵn email hay mật khẩu mẫu. Trường mật khẩu được che, điều khoản chưa chọn |
| LOG-02 | P1 | UI + API | A đăng nhập đúng bằng email khác hoa thường, tải lại trang | 200, đúng A, modal đóng, header và hồ sơ vẫn là A |
| LOG-03 | P1 | UI | Xóa từng trường, nhập email sai, mật khẩu dài 5 rồi 6 | Dưới 6 hoặc email lỗi bị chặn. Đủ 6 chỉ qua bước kiểm tra định dạng |
| LOG-04 | P1 | UI | Nhập đúng, bỏ chọn điều khoản rồi gửi | Cảnh báo, không gọi login. Chọn lại thì gửi được |
| LOG-05 | P0 | API + UI | Dùng fixture A sai mật khẩu và email mới chưa đăng ký | Cùng 401 INVALID_CREDENTIALS, cùng thông báo chung, không đăng nhập |
| LOG-06 | P0 | API | B nhập đúng thông tin | 403 ACCESS_DENIED, không cấp phiên |
| LOG-07 | P0 | API | G chưa đặt mật khẩu, thử form email bằng dữ liệu test | 401, không tạo thêm user hoặc tự đặt mật khẩu |
| LOG-08 | P1 | UI | Mô phỏng lỗi mạng khi gửi, sửa trường rồi gửi lại sau khi API phục hồi | Hiện lỗi, hết trạng thái chờ, xóa lỗi chung khi sửa, cho thử lại |
| LOG-09 | P1 | Unit + UI | Mở modal từ thao tác có callback, đăng nhập thành công. Lặp lại với hủy rồi đăng nhập từ header | Callback chạy đúng một lần khi thành công, không kích hoạt thao tác đã hủy |
| LOG-10 | P2 | UI | Bật rồi tắt hiện mật khẩu, mở Quên mật khẩu | Giá trị không đổi, che lại được. Hiện hướng dẫn liên hệ hỗ trợ, không kỳ vọng email reset |
| LOG-11 | P0 | UI | A đăng xuất qua menu, reload, mở lại hồ sơ | Xóa access, refresh và user local của storefront. Không hiển thị thông tin A, không kỳ vọng API logout vì hiện chưa có |

## 3. Google OAuth

Nguồn [callback](../frontend/src/views/OAuthCallbackView.vue), [mã đăng nhập](../backend/src/main/java/com/project/techstore/auth/oauth2/OAuthLoginCodeService.java), [dịch vụ](../backend/src/main/java/com/project/techstore/auth/service/AuthService.java). Tách kiểm thử callback giả trên UI khỏi kiểm thử service, không dùng tài khoản Google cá nhân.

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| GGL-01 | P1 | UI | Nhấn Google trước và sau khi chọn điều khoản, chặn điều hướng ở biên local | Lần đầu ở lại modal, lần sau điều hướng tới /oauth2/authorization/google |
| GGL-02 | P1 | Unit | Provider giả trả subject mới, email đã xác minh, tên hợp lệ hoặc thiếu | Tạo USER hoạt động, không có mật khẩu local, thiếu tên thì dùng phần trước @ |
| GGL-03 | P0 | Unit | G đăng nhập lại với cùng provider và subject | Cùng ID, không thêm người dùng |
| GGL-04 | P0 | Unit | Thiếu email, thiếu subject hoặc email chưa xác minh | Thiếu dữ liệu trả INVALID_REQUEST, chưa xác minh trả ACCESS_DENIED, không cấp phiên |
| GGL-05 | P0 | Unit | Email trùng A, chưa liên kết với provider | EMAIL_ALREADY_EXISTS, không tự liên kết hoặc thay đổi A |
| GGL-06 | P0 | Unit | Khóa G trước đăng nhập hoặc sau khi tạo mã nhưng trước exchange | Từ chối cấp phiên trong cả hai trường hợp |
| GGL-07 | P1 | UI + API | Callback có mã mới còn hạn, trả exchange thành công | 200, lưu đúng phiên G, thay URL về /, không còn mã trên URL hiện tại |
| GGL-08 | P1 | UI | Callback có error hoặc thiếu code | Không gọi exchange, hiển thị lỗi và có thể về trang chủ |
| GGL-09 | P0 | Unit + API | Dùng mã thử một lần rồi dùng lại. Độc lập kiểm tra mã trống và mã quá 2 phút bằng đồng hồ test | Mã dùng một lần. Các lượt không hợp lệ trả 400, không phát hành thêm phiên |

## 4. Phiên và hồ sơ

Nguồn [client](../frontend/src/api/client.ts), [AuthService](../backend/src/main/java/com/project/techstore/auth/service/AuthService.java), [filter](../backend/src/main/java/com/project/techstore/auth/security/JwtAuthenticationFilter.java), [SecurityConfig](../backend/src/main/java/com/project/techstore/common/config/SecurityConfig.java).

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| SES-01 | P0 | API | GET me lúc chưa đăng nhập, sau đó dùng phiên A hợp lệ | 401 rồi 200, hồ sơ đúng A, không trả mật khẩu |
| SES-02 | P1 | API | A gọi refresh với refresh token hợp lệ rồi GET me bằng phiên vừa nhận | 200, có cặp token, me vẫn là A. Không suy diễn token cũ đã bị thu hồi |
| SES-03 | P1 | Unit + API | Refresh với trường trống hoặc fixture đã hết hạn | 400, trường trống là lỗi validation, hết hạn là INVALID_REFRESH_TOKEN |
| SES-04 | P0 | Unit + API | Tạo phiên A rồi admin test khóa A, gọi me và refresh trong môi trường cô lập | me không trả hồ sơ. D5 refresh cũng phải từ chối, không cấp phiên mới |
| SES-05 | P1 | UI | Giả lập 401 trên yêu cầu riêng tư khi đang ở trang tài khoản, quan sát trước và sau reload | D6 không để header vẫn hiện A khi phiên đã mất, không lặp vô hạn |
| SES-06 | P1 | UI | Mô phỏng GET me lỗi kết nối và phân biệt với 401 | D7 báo lỗi kết nối và cho thử lại, không kết luận sai mật khẩu |
| SES-07 | P0 | UI | A đăng xuất, user khác đăng nhập trên cùng trình duyệt, mở hồ sơ, giỏ, wishlist | Chỉ hiện dữ liệu của phiên mới, không dùng cache riêng của A |

## 5. Backoffice và phân quyền

Nguồn [admin store](../admin/src/stores/auth.ts), [router](../admin/src/router/index.ts), [client](../admin/src/api/client.ts), [UserController](../backend/src/main/java/com/project/techstore/user/controller/UserController.java). Kiểm tra bằng fixture và API trong môi trường test.

| ID | Mức | Tầng | Điều kiện và bước | Kết quả mong đợi |
|---|---|---|---|---|
| ADM-01 | P0 | UI | Khách mở thẳng /users và /orders bên admin | Chuyển /login, không hiển thị dữ liệu quản trị |
| ADM-02 | P0 | UI | A nhập thông tin đúng vào form admin | Backend có thể xác thực thành công nhưng UI từ chối vai trò USER, không lưu phiên admin |
| ADM-03 | P1 | UI | M đăng nhập, tải lại, quay về /login | Dashboard truy cập được, phiên ADMIN hợp lệ không phải đăng nhập lại |
| ADM-04 | P0 | API | GET /api/v1/users/admin với khách, A, M | Lần lượt 401, 403, 200. Hai lượt đầu không trả danh sách |
| ADM-05 | P0 | UI | Giả lập phiên admin hết hạn và API trả 401, reload | Xóa phiên admin, quay lại login, không lặp điều hướng |
| ADM-06 | P0 | UI | Cùng trình duyệt mở A tại 3000 và M tại 3001. Đăng xuất từng bên trong hai lượt riêng | Đăng xuất một ứng dụng không làm đổi danh tính ở ứng dụng kia |
| ADM-07 | P0 | UI + API | M mở khóa B trong DB test, B đăng nhập lại ở storefront | B truy cập được với vai trò ban đầu, không được cấp quyền ADMIN |

## Quyết định nghiệp vụ đề xuất

| Mã | Điều quan sát được | Đề xuất để duyệt |
|---|---|---|
| D1 | UI giới hạn 50, DTO cho 100, service trim sau validation | Cho phép 2–100 ký tự sau trim ở cả hai nơi |
| D2 | UI đăng ký thiếu giới hạn trên | Đồng bộ 6–32 với DTO. Không áp trần mới cho form login |
| D3 | UI gửi phoneNumber, DTO nhận phone. UI loại khoảng trắng khi kiểm tra nhưng gửi giá trị gốc. Cả hai regex có dấu gạch đứng trong lớp ký tự | Gửi phone đã chuẩn hóa, bỏ trường khi trống, chỉ nhận đầu mạng 3, 5, 7, 8, 9. Xác minh lưu thật trước khi kết luận lỗi |
| D4 | Modal khởi tạo sẵn cả hai trường trong source | Để trống, cho trình quản lý mật khẩu của người dùng tự điền |
| D5 | Login, OAuth và filter kiểm tra khóa. Hàm refresh chưa thấy kiểm tra tương đương | Tài khoản khóa không nhận phiên mới, trả 403 khi refresh. Cần xác minh bằng test |
| D6 | Có hàm refresh nhưng chưa thấy client tự gọi. Interceptor 401 storefront chỉ xóa hai khóa local | Giai đoạn này kết thúc phiên nhất quán khi gặp 401 ở API riêng tư. Nếu chọn tự refresh sẽ bổ sung nhóm ca riêng |
| D7 | Store có thể logout khi tải profile lỗi | Phân biệt mất mạng với mất quyền. Ẩn dữ liệu chưa xác minh và cho thử lại khi lỗi tạm thời |

## Thứ tự thực thi sau khi duyệt

1. Đối chiếu test hiện có trong backend/src/test, frontend/src và admin/src. Tái sử dụng test service cho Google và thời hạn, tránh chờ thật.
2. Chạy UI không ghi dữ liệu trước, sau đó test API và tích hợp trên DB test. Dùng video với fixture giả, không ghi dữ liệu đăng nhập thật.
3. Chạy lại các luồng giao diện chính trên desktop và mobile. Đánh dấu Blocked nếu thiếu fixture hoặc môi trường. Tách lỗi sản phẩm khỏi lỗi test, không bỏ qua assertion để lấy Pass.
