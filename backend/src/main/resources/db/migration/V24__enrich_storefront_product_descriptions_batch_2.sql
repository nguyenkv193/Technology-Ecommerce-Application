-- Product-specific storefront copy from official or exact-model sources.
-- Sources:
-- Nubia V70 Max 6GB 128GB: https://fptshop.com.vn/dien-thoai/nubia-v70-max
-- Nubia V70 Max manufacturer specifications: https://www.ztedevices.com.my/nubia/nubia-v-series/nubia-v70-max
-- OPPO Reno15 F 5G: https://www.oppo.com/vn/smartphones/series-reno/reno15-f/specs/
-- JBL Go 5: https://www.jbl.com/GO-5.html
-- Panasonic KX-TS500MX: https://panasonic.oa.hk/mobile/english/products/telecommunications/integrated-telephone/corded-phone/kx-ts500mx.aspx

WITH product_copy(product_id, description, section_1, section_2, section_3) AS (
    VALUES
        (466,
         $$Nubia V70 Max bản 6GB RAM và 128GB bộ nhớ trong có màn hình IPS LCD 6,9 inch HD+ tần số quét 120Hz, camera sau 50MP, NFC và pin 6.000mAh hỗ trợ sạc 22,5W. Đây là mẫu điện thoại 4G; RAM động có thể mở rộng theo thông tin nhà sản xuất.$$,
         jsonb_build_object('heading', $$Màn hình lớn và bộ nhớ$$, 'body', $$Màn hình IPS LCD 6,9 inch có độ phân giải HD+ 720 × 1640 và tần số quét tối đa 120Hz. Cấu hình của bản này gồm RAM vật lý 6GB và bộ nhớ trong 128GB; sản phẩm hỗ trợ thẻ nhớ microSD. Nubia công bố cơ chế mở rộng RAM động thêm tối đa 6GB, phần dung lượng này dùng bộ nhớ lưu trữ và không thay thế RAM vật lý.$$),
         jsonb_build_object('heading', $$Camera và kết nối$$, 'body', $$Cụm camera sau gồm camera chính 50MP, camera phụ 2MP và cảm biến AI theo thông số của nhà sản xuất. Máy hỗ trợ NFC, hai SIM và mạng di động đến 4G; sản phẩm không hỗ trợ 5G. Các tính năng NFC và băng tần sử dụng được còn phụ thuộc phiên bản khu vực và nhà mạng.$$),
         jsonb_build_object('heading', $$Pin và sạc$$, 'body', $$Pin có dung lượng công bố 6.000mAh và hỗ trợ sạc 22,5W. Dung lượng pin cho biết sức chứa danh định; thời gian sử dụng thực tế phụ thuộc độ sáng màn hình, kết nối mạng, ứng dụng và cách dùng. Bộ sạc đi kèm cần được đối chiếu theo gói hàng của cửa hàng.$$)),
        (517,
         $$OPPO Reno15 F 5G bản RAM 8GB dùng chip Snapdragon 6 Gen 1, màn hình AMOLED 6,57 inch FHD+ 120Hz và cụm camera sau 50MP, 8MP góc siêu rộng, 2MP macro. Máy có camera trước 50MP, pin 7.000mAh theo dung lượng điển hình và sạc nhanh SUPERVOOC tối đa 80W.$$,
         jsonb_build_object('heading', $$Màn hình AMOLED và cấu hình$$, 'body', $$Màn hình AMOLED 6,57 inch có độ phân giải 2372 × 1080, tần số quét tối đa 120Hz và độ sáng HBM điển hình 1.400 nit theo công bố của OPPO. Bộ xử lý Snapdragon 6 Gen 1 gồm CPU 8 nhân và GPU Adreno 710; phiên bản trong tên sản phẩm có RAM 8GB. Mức sáng và tần số quét thực tế thay đổi theo nội dung hiển thị và cài đặt.$$),
         jsonb_build_object('heading', $$Camera trước và sau$$, 'body', $$Cụm camera sau gồm camera góc rộng 50MP có lấy nét tự động và chống rung quang học OIS, camera góc siêu rộng 8MP và camera macro 2MP. Camera trước 50MP hỗ trợ lấy nét tự động. Máy hỗ trợ quay video 4K ở 30 hình/giây; các chế độ quay cụ thể thay đổi tùy camera và thiết lập.$$),
         jsonb_build_object('heading', $$Pin và sạc nhanh$$, 'body', $$OPPO công bố dung lượng pin điển hình 7.000mAh, dung lượng định mức 6.830mAh và sạc SUPERVOOC tối đa 80W. Tốc độ sạc phụ thuộc bộ sạc, cáp và điều kiện sử dụng tương thích. Thông số cấu hình, màu sắc và dung lượng lưu trữ có thể khác giữa các biến thể hoặc thị trường.$$)),
        (984,
         $$JBL Go 5 là loa Bluetooth di động có củ loa 45mm, công suất 4,8W RMS và Bluetooth 6.0. Loa hỗ trợ phát âm thanh lossless qua USB-C, chuẩn chống bụi và nước IP68, chống va đập khi rơi; thời lượng phát nhạc được công bố lên đến 8 giờ, cộng thêm tối đa 2 giờ với Playtime Boost.$$,
         jsonb_build_object('heading', $$Âm thanh và kết nối$$, 'body', $$JBL Go 5 dùng một củ loa 45mm, công suất 4,8W RMS và dải tần đáp ứng 87Hz–20kHz theo thông số JBL. Loa kết nối không dây bằng Bluetooth 6.0; cổng USB-C hỗ trợ phát âm thanh lossless khi nguồn nhạc và ứng dụng tương thích. Chất lượng và âm lượng thực tế còn phụ thuộc nội dung phát và môi trường nghe.$$),
         jsonb_build_object('heading', $$Thiết kế di động và ghép loa$$, 'body', $$Thân loa có kích thước khoảng 10,1 × 7,74 × 4,3cm và khối lượng khoảng 230g. JBL công bố chuẩn IP68 chống bụi, chống nước và khả năng chịu rơi. Có thể ghép hai loa Go 5 bằng AirTouch để phát stereo hoặc kết nối với các loa JBL tương thích Auracast; khả năng kết nối phụ thuộc thiết bị cùng chuẩn tương thích.$$),
         jsonb_build_object('heading', $$Thời lượng pin và phụ kiện$$, 'body', $$Thời lượng phát nhạc tối đa được công bố là 8 giờ và có thể tăng thêm tối đa 2 giờ bằng chế độ Playtime Boost; thời lượng thay đổi theo mức âm lượng và nội dung phát. Thời gian sạc công bố khoảng 3 giờ. Hộp theo trang JBL gồm loa và tài liệu; cáp USB không đi kèm.$$)),
        (319,
         $$Panasonic KX-TS500MX là điện thoại bàn có dây, có thể đặt trên bàn hoặc gắn tường. Máy hỗ trợ chọn kiểu quay số tone/pulse, quay lại số vừa gọi bằng một nút và chỉnh chuông ở mức tắt, thấp hoặc cao. Mẫu này không có màn hình LCD, loa ngoài, danh bạ, hiển thị số gọi đến hay bộ nhớ quay số nhanh.$$,
         jsonb_build_object('heading', $$Điện thoại có dây, đặt bàn hoặc gắn tường$$, 'body', $$KX-TS500MX kết nối qua đường dây điện thoại và có thể đặt trên bàn hoặc lắp treo tường. Máy hỗ trợ lựa chọn phương thức quay số tone hoặc pulse và có chức năng quay lại số gần nhất chỉ bằng một nút. Thiết kế tập trung vào các thao tác gọi và nhận cuộc gọi cơ bản.$$),
         jsonb_build_object('heading', $$Điều chỉnh chuông và giới hạn tính năng$$, 'body', $$Chuông có ba lựa chọn: tắt, âm lượng thấp hoặc âm lượng cao. Theo bảng thông số Panasonic, máy không có màn hình LCD, loa ngoài, danh bạ, hiển thị số gọi đến, jack tai nghe hoặc bộ nhớ gọi nhanh. Vì vậy, người dùng cần xem các giới hạn này nếu cần lưu số liên hệ hoặc nghe gọi rảnh tay.$$),
         jsonb_build_object('heading', $$Kích thước và lắp đặt$$, 'body', $$Kích thước công bố là 150 × 200 × 96mm và khối lượng khoảng 475g. Khả năng gắn tường giúp bố trí điện thoại ở vị trí cố định; trước khi lắp cần kiểm tra ổ cắm đường dây và vị trí đi dây phù hợp.$$))
)
UPDATE products p
SET description = pc.description,
    updated_at = NOW()
FROM product_copy pc
WHERE p.id = pc.product_id;

WITH product_copy(product_id, section_1, section_2, section_3) AS (
    VALUES
        (466,
         jsonb_build_object('heading', $$Màn hình lớn và bộ nhớ$$, 'body', $$Màn hình IPS LCD 6,9 inch có độ phân giải HD+ 720 × 1640 và tần số quét tối đa 120Hz. Cấu hình của bản này gồm RAM vật lý 6GB và bộ nhớ trong 128GB; sản phẩm hỗ trợ thẻ nhớ microSD. Nubia công bố cơ chế mở rộng RAM động thêm tối đa 6GB, phần dung lượng này dùng bộ nhớ lưu trữ và không thay thế RAM vật lý.$$),
         jsonb_build_object('heading', $$Camera và kết nối$$, 'body', $$Cụm camera sau gồm camera chính 50MP, camera phụ 2MP và cảm biến AI theo thông số của nhà sản xuất. Máy hỗ trợ NFC, hai SIM và mạng di động đến 4G; sản phẩm không hỗ trợ 5G. Các tính năng NFC và băng tần sử dụng được còn phụ thuộc phiên bản khu vực và nhà mạng.$$),
         jsonb_build_object('heading', $$Pin và sạc$$, 'body', $$Pin có dung lượng công bố 6.000mAh và hỗ trợ sạc 22,5W. Dung lượng pin cho biết sức chứa danh định; thời gian sử dụng thực tế phụ thuộc độ sáng màn hình, kết nối mạng, ứng dụng và cách dùng. Bộ sạc đi kèm cần được đối chiếu theo gói hàng của cửa hàng.$$)),
        (517,
         jsonb_build_object('heading', $$Màn hình AMOLED và cấu hình$$, 'body', $$Màn hình AMOLED 6,57 inch có độ phân giải 2372 × 1080, tần số quét tối đa 120Hz và độ sáng HBM điển hình 1.400 nit theo công bố của OPPO. Bộ xử lý Snapdragon 6 Gen 1 gồm CPU 8 nhân và GPU Adreno 710; phiên bản trong tên sản phẩm có RAM 8GB. Mức sáng và tần số quét thực tế thay đổi theo nội dung hiển thị và cài đặt.$$),
         jsonb_build_object('heading', $$Camera trước và sau$$, 'body', $$Cụm camera sau gồm camera góc rộng 50MP có lấy nét tự động và chống rung quang học OIS, camera góc siêu rộng 8MP và camera macro 2MP. Camera trước 50MP hỗ trợ lấy nét tự động. Máy hỗ trợ quay video 4K ở 30 hình/giây; các chế độ quay cụ thể thay đổi tùy camera và thiết lập.$$),
         jsonb_build_object('heading', $$Pin và sạc nhanh$$, 'body', $$OPPO công bố dung lượng pin điển hình 7.000mAh, dung lượng định mức 6.830mAh và sạc SUPERVOOC tối đa 80W. Tốc độ sạc phụ thuộc bộ sạc, cáp và điều kiện sử dụng tương thích. Thông số cấu hình, màu sắc và dung lượng lưu trữ có thể khác giữa các biến thể hoặc thị trường.$$)),
        (984,
         jsonb_build_object('heading', $$Âm thanh và kết nối$$, 'body', $$JBL Go 5 dùng một củ loa 45mm, công suất 4,8W RMS và dải tần đáp ứng 87Hz–20kHz theo thông số JBL. Loa kết nối không dây bằng Bluetooth 6.0; cổng USB-C hỗ trợ phát âm thanh lossless khi nguồn nhạc và ứng dụng tương thích. Chất lượng và âm lượng thực tế còn phụ thuộc nội dung phát và môi trường nghe.$$),
         jsonb_build_object('heading', $$Thiết kế di động và ghép loa$$, 'body', $$Thân loa có kích thước khoảng 10,1 × 7,74 × 4,3cm và khối lượng khoảng 230g. JBL công bố chuẩn IP68 chống bụi, chống nước và khả năng chịu rơi. Có thể ghép hai loa Go 5 bằng AirTouch để phát stereo hoặc kết nối với các loa JBL tương thích Auracast; khả năng kết nối phụ thuộc thiết bị cùng chuẩn tương thích.$$),
         jsonb_build_object('heading', $$Thời lượng pin và phụ kiện$$, 'body', $$Thời lượng phát nhạc tối đa được công bố là 8 giờ và có thể tăng thêm tối đa 2 giờ bằng chế độ Playtime Boost; thời lượng thay đổi theo mức âm lượng và nội dung phát. Thời gian sạc công bố khoảng 3 giờ. Hộp theo trang JBL gồm loa và tài liệu; cáp USB không đi kèm.$$)),
        (319,
         jsonb_build_object('heading', $$Điện thoại có dây, đặt bàn hoặc gắn tường$$, 'body', $$KX-TS500MX kết nối qua đường dây điện thoại và có thể đặt trên bàn hoặc lắp treo tường. Máy hỗ trợ lựa chọn phương thức quay số tone hoặc pulse và có chức năng quay lại số gần nhất chỉ bằng một nút. Thiết kế tập trung vào các thao tác gọi và nhận cuộc gọi cơ bản.$$),
         jsonb_build_object('heading', $$Điều chỉnh chuông và giới hạn tính năng$$, 'body', $$Chuông có ba lựa chọn: tắt, âm lượng thấp hoặc âm lượng cao. Theo bảng thông số Panasonic, máy không có màn hình LCD, loa ngoài, danh bạ, hiển thị số gọi đến, jack tai nghe hoặc bộ nhớ gọi nhanh. Vì vậy, người dùng cần xem các giới hạn này nếu cần lưu số liên hệ hoặc nghe gọi rảnh tay.$$),
         jsonb_build_object('heading', $$Kích thước và lắp đặt$$, 'body', $$Kích thước công bố là 150 × 200 × 96mm và khối lượng khoảng 475g. Khả năng gắn tường giúp bố trí điện thoại ở vị trí cố định; trước khi lắp cần kiểm tra ổ cắm đường dây và vị trí đi dây phù hợp.$$))
)
UPDATE product_storefront_contents psc
SET content = jsonb_set(
        psc.content,
        '{storySections}',
        jsonb_build_array(
            COALESCE(psc.content->'storySections'->0, '{}'::jsonb) || pc.section_1,
            pc.section_2,
            pc.section_3
        ),
        TRUE
    ),
    updated_at = NOW()
FROM product_copy pc
WHERE psc.product_id = pc.product_id;
