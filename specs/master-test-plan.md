# Kế hoạch kiểm thử tổng thể TechStore

Mốc khảo sát 0f2f8eb và bộ E2E local. Đây là kế hoạch để duyệt trước khi viết thêm automation. Các kỳ vọng dưới đây cần kiểm chứng, chưa phải kết quả chạy.

## 1. Phạm vi và bằng chứng

- [Storefront](../frontend/src/router/index.ts) và [admin](../admin/src/router/index.ts) là hai ứng dụng Vue khác nhau. Đăng nhập khách dùng modal, quản trị có trang login riêng. Kiểm tra cả trạng thái sau reload và sự nhất quán giữa hai ứng dụng.
- [95 ánh xạ HTTP trong 20 controller Spring](api-inventory.md) là danh mục để đối chiếu. Một route có thể cần nhiều ca theo vai trò, dữ liệu và trạng thái. Chưa tính callback do framework xử lý.
- [Migration PostgreSQL V1–V25](../backend/src/main/resources/db/migration) mô tả người dùng, địa chỉ, catalog, biến thể, giỏ hàng, đơn hàng, hình ảnh, đánh giá, hành vi, sổ điểm, thông báo và dữ liệu nội dung. Đối chiếu trạng thái cuối sau migration, chẳng hạn V10 đã bỏ outbox tìm kiếm.
- [FastAPI](../aiservice/app/routers/recommendations.py) phục vụ gợi ý. Tách kiểm tra hợp đồng API, chất lượng xếp hạng offline và khả năng hiển thị khi AI không sẵn sàng.
- Đã rà soát cấu trúc, route, controller, migration, logic trọng yếu và danh mục test. Chưa duyệt từng dòng mã, chạy lại toàn bộ suite hay kiểm chứng tích hợp ngoài. Chưa thấy nghiệp vụ voucher độc lập trong backend. Phần giảm bằng điểm thuộc checkout.
- Mốc E2E hiện tại gồm [seed](../e2e/tests/seed.spec.ts) và [chuyển form](../e2e/tests/authentication.spec.ts) chạy trên Chromium desktop và Pixel 5 giả lập. 4/4 lượt đạt. Chưa đăng nhập thật, chưa gửi đăng ký. Test quản lý user admin từng lỗi cần chạy lại để xác lập baseline.

## 2. Thứ tự và tiêu chí nghiệm thu dự kiến

P0 chặn phát hành nếu sai quyền, sai tiền, sai tồn hoặc mất dữ liệu. P1 là luồng chính cần ổn định. P2 là cải thiện trải nghiệm. Thực hiện theo thứ tự phụ thuộc trong bảng. Mã đầu dòng dùng làm tiền tố cho test case và báo cáo lỗi.

| Nhóm | Mức | Ca trọng tâm và kết quả cần đối chiếu | Tầng |
|---|---|---|---|
| AUTH | P0 | Đăng ký hợp lệ, trùng email, sai định dạng, đăng nhập sai/đúng, tài khoản khóa, refresh, logout, Google callback thành công/hủy. Khách không vào admin, user thường không nhận dữ liệu quản trị. | Vue, Spring, E2E |
| USER | P0 | Sửa hồ sơ, đổi mật khẩu, thêm/sửa/xóa địa chỉ và chuyển mặc định. Không có hai mặc định, dữ liệu A và B tách biệt. Kiểm tra lại ở checkout. | API, E2E |
| CAT | P1 | Danh mục, thương hiệu, menu, tìm kiếm có dấu, gợi ý, lọc kết hợp, sort, phân trang, rỗng, quay lại. Đổi biến thể cập nhật giá, tồn, ảnh, thông số. | Vue, API, E2E |
| ADM-CAT | P1 | CRUD danh mục, thương hiệu, sản phẩm, SKU, biến thể, thông số và nội dung storefront. So sánh sau reload bên khách. Ảnh nhiều file, ảnh bìa, giới hạn 5 MB, hủy trước lưu không upload, retry không tải lại file đã thành công. | API, E2E với upload giả lập |
| CART | P0 | Thêm cùng biến thể và khác biến thể, đổi số lượng 0/1/tồn/tồn+1, xóa, reload, giá hoặc tồn đổi trước checkout. Tổng đúng, không có số lượng âm hay hàng của tài khoản khác. | Spring, API, E2E |
| CHECKOUT | P0 | Giỏ trống, thiếu địa chỉ, hàng hết, bấm lặp, hai phiên cùng mua chiếc cuối. So sánh dòng đơn với biến thể, tổng, tồn, điểm và giỏ sau cả thành công lẫn rollback. | Spring + PostgreSQL, E2E |
| PAY | P0 | COD, BANK_TRANSFER qua VietQR/SePay và VNPAY. Tạo URL, đổi phương thức, hủy, timeout, callback đến trễ hoặc lặp. Đối chiếu trạng thái server với trang kết quả và đơn trong admin. Không ghi nhận tiền hai lần. | Service, API mô phỏng, E2E |
| ORDER | P0 | Danh sách, lọc, chi tiết, trạng thái PENDING → CONFIRMED → SHIPPING → DELIVERED. Thử hủy khi đang giao, đã giao, đã hủy. Kiểm tra đồng bộ hai phía và hoàn kho đúng một lần. | API, E2E |
| POINT | P0 | 1 điểm = 100 đồng. Thử 0, đúng trần, vượt trần, vượt số dư. Trần là min(số dư, phần nguyên tổng/100). So khớp số dư và lịch sử sau dùng, hủy, hết hạn, giao và thanh toán. | Spring, DB, E2E |
| REV | P1 | Khách chỉ đọc. Chưa mua, đơn hủy, chưa giao hoặc chưa trả tiền không được ghi. DELIVERED và PAID mới được đánh giá, mua nhiều biến thể vẫn một bài mỗi user/sản phẩm. Sửa bài, sao 0/1/5/6, kiểm tra trung bình và số lượng. | API, E2E |
| WISH | P1 | Thêm, bỏ, thêm lại, kiểm tra biểu tượng và danh sách sau reload, đổi tài khoản không lẫn dữ liệu. | API, E2E |
| NOTIFY | P1 | Thay đổi đơn và thanh toán, kiểm tra danh sách, số chưa đọc, đánh dấu một/tất cả, lặp lại không làm lệch bộ đếm. | API, E2E |
| ADM-USER | P0 | Dashboard, danh sách, lọc, khóa và mở khóa khách thử nghiệm. Đối chiếu quyền khi đăng nhập lại và phiên đang mở. | Vue, API, E2E |
| CONTENT | P1 | Banner bật/tắt, click, liên kết. Tin nổi bật, chuyên mục, slug, xuất bản và ẩn. Crawl bằng fixture, không gọi nguồn thật. | API, E2E |
| AI | P1 | Hành vi xem, tìm, mua, rating và analytics. GET /api/v1/recommend/similar/{product_id} với limit 0/1/50/51. POST /api/v1/recommend/user với content_based, collaborative, hybrid. Kiểm tra không trùng, lịch sử rỗng, thiếu kết quả và AI ngừng. | pytest, Spring, E2E |
| CHAT | P1 | Truy vấn sản phẩm có/không có dữ liệu, dịch vụ timeout, reindex trong môi trường test. So dữ kiện trả về với catalog, không so khớp nguyên văn câu trả lời. | Spring, E2E giả lập |
| UI | P1/P2 | 320, 390, 768 và 1440 px. Header, menu tin tức, lọc, slide, CTA, modal, bàn phím, giảm chuyển động. API chậm có loading, cache không gọi API không nháy, lỗi không kẹt. | Vue, E2E |

## 3. Ba luồng tích hợp ưu tiên

1. **COD**. Admin tạo sản phẩm hai biến thể. Khách A mua một biến thể, dùng điểm. Admin giao và ghi nhận thanh toán. A nhận điểm và sửa được đánh giá. B chưa mua không thể đánh giá. Đối chiếu tồn từng SKU, lịch sử điểm, số đánh giá và thông báo.
2. **Đơn online hết hạn**. Tạo đơn có dùng điểm, cho đồng hồ test vượt hạn, chạy xử lý hết hạn hai lượt. Chỉ hoàn kho và điểm một lần. Mô phỏng sự kiện đến trễ và ghi nhận cách đối soát trước khi chốt kỳ vọng.
3. **Thanh toán online thành công**. Dùng dữ liệu giả lập, đảo thứ tự trang return và thông báo server, gửi lại cùng sự kiện. Sau reload, hai giao diện phải hiển thị cùng một đơn và một kết quả. Chỉ cộng điểm sau giao và thanh toán.

### Rủi ro cần xác minh trước khi kết luận lỗi

- [OrderService.updateOrderStatus](../backend/src/main/java/com/project/techstore/order/service/OrderService.java#L279) gán trạng thái mới trực tiếp và hoàn kho khi chuyển sang CANCELLED từ trạng thái khác. Chưa thấy kiểm tra chuyển trạng thái tại hàm này. Kiểm tra đơn đã hủy có thể mở lại rồi bị hoàn kho lần hai không. Đề xuất coi CANCELLED là trạng thái cuối.
- [OrderService](../backend/src/main/java/com/project/techstore/order/service/OrderService.java#L403) kiểm tra giao dịch điểm đã tồn tại. Cần kiểm tra đồng thời bằng DB test, vì chạy lặp tuần tự chưa chứng minh được tính nhất quán khi có hai giao dịch.
- [Ảnh sản phẩm](../admin/src/components/products/ProductImages.vue) được tải trước API lưu. Mô phỏng lưu thất bại sau khi upload, thử lại và rời form. Cần chốt cách dọn ảnh chưa được gắn vào sản phẩm.

## 4. Môi trường và quy trình

- Chạy local, storefront 3000, admin 3001. Smoke hiện tại chỉ đọc. Trước test ghi cần DB test biệt lập, dữ liệu tạo theo mã lần chạy, tài khoản A/B, admin test, tài khoản khóa, SKU tồn 0/1/nhiều và số dư điểm biết trước. Dọn đúng fixture đã tạo. Không dùng dữ liệu hoặc tài khoản production.
- Giả lập Google, Cloudinary, SePay, VNPay, crawler và mô hình ngoài ở biên tích hợp. Dùng sandbox riêng khi cần xác minh nhà cung cấp. Không thanh toán thật. Tách test mock khỏi test xuyên hệ thống thực.
- Tận dụng JUnit, Vitest và pytest hiện có cho logic và biên. Dùng Playwright cho hành trình trình duyệt, API và đồng bộ giữa hai giao diện. Pixel 5 giả lập không đại diện cho Safari hay thiết bị thật.
- Mỗi module lập bảng ID, quy tắc và nguồn, mức ưu tiên, tiền điều kiện, dữ liệu, bước, kết quả mong đợi, hậu điều kiện, tầng test, trạng thái và bằng chứng. Duyệt bảng trước khi sinh code. Phân biệt lỗi sản phẩm, lỗi test, dữ liệu và môi trường. Không sửa kỳ vọng để che lỗi.
- Chốt module khi tất cả P0 trong phạm vi đã chạy và đạt, không còn lỗi nghiêm trọng chưa xử lý, P1/P2 chưa đạt có người quyết định và lý do. Retest lỗi đã sửa và chạy lại luồng liên quan trước commit. Chỉ đưa vào CI sau khi test ổn định và được duyệt.
- [Cách chạy và xem video](../e2e/README.md). Báo cáo, video, trace chỉ lưu local. Không đưa thông tin đăng nhập, token hoặc dữ liệu thật vào bằng chứng chia sẻ.
