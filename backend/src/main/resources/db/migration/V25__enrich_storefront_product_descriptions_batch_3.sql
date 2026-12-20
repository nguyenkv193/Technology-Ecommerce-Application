-- Product-specific tablet copy based on manufacturer specifications.
-- Sources:
-- HONOR Pad X7: https://www.honor.com/global/tablets/honor-pad-x7/spec/
-- HUAWEI MatePad SE 11: https://consumer.huawei.com/en/tablets/matepad-se-11/
-- OPPO Pad SE: https://www.oppo.com/vn/accessories/oppo-pad-se/
-- OPPO Pad SE Wi-Fi specifications: https://www.oppo.com/vn/accessories/oppo-pad-se/specs-wifi/
-- HONOR Pad X8b: https://www.honor.com/ae-en/tablets/honor-pad-x8b/spec/
-- HONOR Pad X8b 4GB+128GB Wi-Fi model: https://www.honor.com/sa-en/support/tablets/honor-pad-x8b/

WITH product_copy(product_id, description, section_1, section_2, section_3) AS (
    VALUES
        (525,
         $$HONOR Pad X7 Wi-Fi bản RAM 4GB có màn hình IPS LCD 8,7 inch độ phân giải 1340 × 800 và tần số quét 90Hz. Máy dùng chip Snapdragon 680 tám nhân, pin dung lượng điển hình 7.020mAh, camera sau 8MP và camera trước 5MP.$$,
         jsonb_build_object('heading', $$Màn hình nhỏ gọn 8,7 inch$$, 'body', $$Màn hình IPS LCD có độ phân giải 1340 × 800, mật độ 180 ppi và tần số quét tối đa 90Hz; người dùng có thể chọn mức 60Hz hoặc 90Hz. Kích thước 8,7 inch phù hợp khi cần một máy tính bảng gọn để đọc, xem nội dung hoặc mang theo. Diện tích hiển thị thực tế nhỏ hơn một chút do góc màn hình được bo tròn.$$),
         jsonb_build_object('heading', $$Chip xử lý và camera$$, 'body', $$Máy sử dụng Snapdragon 680 tiến trình 6nm với CPU tám nhân. Camera sau có độ phân giải 8MP, camera trước 5MP; các thông số này phục vụ chụp ảnh cơ bản và cuộc gọi video. Kết quả thực tế còn phụ thuộc ánh sáng, ứng dụng và cách sử dụng.$$),
         jsonb_build_object('heading', $$Pin và kết nối Wi-Fi$$, 'body', $$Pin có dung lượng điển hình 7.020mAh, dung lượng định mức 6.900mAh theo thông số HONOR. Phiên bản này hỗ trợ Wi-Fi 5 ở băng tần 2,4GHz và 5GHz cùng Bluetooth 5.0. Thời gian sử dụng thực tế phụ thuộc độ sáng, ứng dụng và chất lượng kết nối.$$)),
        (526,
         $$HUAWEI MatePad SE 11 Wi-Fi bản RAM 4GB có màn hình IPS 11 inch độ phân giải 1920 × 1200, thân kim loại dày khoảng 6,9mm và khối lượng khoảng 475g. Máy được trang bị bốn loa HUAWEI Histen, pin 7.700mAh và hỗ trợ sạc 22,5W.$$,
         jsonb_build_object('heading', $$Màn hình FullView 11 inch$$, 'body', $$Màn hình IPS 11 inch có độ phân giải 1920 × 1200, mật độ 207 ppi và tỷ lệ màn hình so với thân máy khoảng 85% theo số liệu phòng thí nghiệm Huawei. Tấm nền hỗ trợ cảm ứng đa điểm tối đa 10 điểm. Độ sáng công bố là 400 nit; khả năng nhìn ngoài trời phụ thuộc điều kiện ánh sáng xung quanh.$$),
         jsonb_build_object('heading', $$Thân máy và hệ thống âm thanh$$, 'body', $$Thân máy kim loại có kích thước khoảng 252,3 × 163,8 × 6,9mm và khối lượng khoảng 475g. Bốn loa được tinh chỉnh bằng công nghệ HUAWEI Histen 9.0. Bút HUAWEI M-Pen lite tương thích khi mua đúng phiên bản bộ sản phẩm có bút; không mặc định xem bút là phụ kiện đi kèm mọi gói bán.$$),
         jsonb_build_object('heading', $$Pin và phụ kiện sạc$$, 'body', $$Pin có dung lượng điển hình 7.700mAh và hỗ trợ sạc nhanh 22,5W theo thông tin Huawei. Cổng USB-C dùng để sạc và kết nối phụ kiện tương thích. Thời lượng pin thực tế thay đổi theo nội dung xem, độ sáng, kết nối mạng và ứng dụng đang chạy.$$)),
        (529,
         $$OPPO Pad SE Matte Wi-Fi bản 4GB RAM và 128GB bộ nhớ trong có màn hình nhám 11 inch độ phân giải 1920 × 1200, tần số quét tối đa 90Hz. Máy có pin 9.340mAh, sạc SUPERVOOC 33W và hệ thống bốn loa; bản màn hình nhám nặng khoảng 527g.$$,
         jsonb_build_object('heading', $$Màn hình nhám chống phản sáng$$, 'body', $$Màn hình 11 inch có độ phân giải 1920 × 1200 và tần số quét tối đa 90Hz. Phiên bản Matte dùng bề mặt nhám khuếch tán ánh sáng phản chiếu; OPPO mô tả thiết kế này nhằm giảm lóa khi có nguồn sáng xung quanh. Cảm nhận phụ thuộc vị trí sử dụng và điều kiện ánh sáng.$$),
         jsonb_build_object('heading', $$Bộ nhớ và âm thanh$$, 'body', $$Phiên bản Wi-Fi được OPPO Việt Nam niêm yết với RAM 4GB và bộ nhớ trong 128GB. Máy có bốn loa, phù hợp phát nội dung đa phương tiện qua loa tích hợp. Dung lượng bộ nhớ khả dụng thấp hơn mức danh nghĩa do hệ điều hành và ứng dụng cài sẵn sử dụng một phần bộ nhớ.$$),
         jsonb_build_object('heading', $$Pin và thiết kế$$, 'body', $$Pin có dung lượng điển hình tương đương 9.340mAh và hỗ trợ sạc nhanh SUPERVOOC tối đa 33W khi dùng bộ sạc tương thích. Thân máy dày khoảng 7,39mm; bản màn hình nhám nặng khoảng 527g. Cáp dữ liệu USB có trong hộp theo trang thông số OPPO Việt Nam.$$)),
        (532,
         $$HONOR Pad X8b Wi-Fi bản 4GB RAM và 128GB bộ nhớ trong có màn hình IPS 11 inch độ phân giải 1920 × 1200, tần số quét 90Hz và chip Snapdragon 680. Máy có bốn loa, pin dung lượng điển hình 10.100mAh và thân kim loại dày khoảng 7,25mm.$$,
         jsonb_build_object('heading', $$Màn hình 11 inch và cấu hình$$, 'body', $$Màn hình IPS 11 inch có độ phân giải 1920 × 1200, mật độ 207 ppi và tần số quét 90Hz, có thể chuyển giữa 90Hz và 60Hz. Chip Snapdragon 680 dùng CPU tám nhân. Phiên bản Wi-Fi trong danh sách HONOR có cấu hình 4GB RAM và 128GB bộ nhớ trong.$$),
         jsonb_build_object('heading', $$Âm thanh và sử dụng gia đình$$, 'body', $$HONOR trang bị bốn loa công suất lớn và các tính năng HONOR Kids. Màn hình có các công nghệ Eye Comfort của hãng, gồm chế độ eBook và điều chỉnh độ sáng động. Những tính năng phần mềm và nội dung dành cho trẻ em phụ thuộc phiên bản hệ điều hành và khu vực phân phối.$$),
         jsonb_build_object('heading', $$Pin, kết nối và kích thước$$, 'body', $$Pin có dung lượng điển hình 10.100mAh, dung lượng định mức 10.000mAh. Bản Wi-Fi nặng khoảng 499g, thân máy dày 7,25mm và hỗ trợ Wi-Fi 5 cùng Bluetooth 5.0 theo bảng thông số HONOR. Thời lượng sử dụng thực tế thay đổi tùy độ sáng màn hình, mạng và tác vụ.$$))
)
UPDATE products p
SET description = pc.description,
    updated_at = NOW()
FROM product_copy pc
WHERE p.id = pc.product_id;

WITH product_copy(product_id, section_1, section_2, section_3) AS (
    VALUES
        (525,
         jsonb_build_object('heading', $$Màn hình nhỏ gọn 8,7 inch$$, 'body', $$Màn hình IPS LCD có độ phân giải 1340 × 800, mật độ 180 ppi và tần số quét tối đa 90Hz; người dùng có thể chọn mức 60Hz hoặc 90Hz. Kích thước 8,7 inch phù hợp khi cần một máy tính bảng gọn để đọc, xem nội dung hoặc mang theo. Diện tích hiển thị thực tế nhỏ hơn một chút do góc màn hình được bo tròn.$$),
         jsonb_build_object('heading', $$Chip xử lý và camera$$, 'body', $$Máy sử dụng Snapdragon 680 tiến trình 6nm với CPU tám nhân. Camera sau có độ phân giải 8MP, camera trước 5MP; các thông số này phục vụ chụp ảnh cơ bản và cuộc gọi video. Kết quả thực tế còn phụ thuộc ánh sáng, ứng dụng và cách sử dụng.$$),
         jsonb_build_object('heading', $$Pin và kết nối Wi-Fi$$, 'body', $$Pin có dung lượng điển hình 7.020mAh, dung lượng định mức 6.900mAh theo thông số HONOR. Phiên bản này hỗ trợ Wi-Fi 5 ở băng tần 2,4GHz và 5GHz cùng Bluetooth 5.0. Thời gian sử dụng thực tế phụ thuộc độ sáng, ứng dụng và chất lượng kết nối.$$)),
        (526,
         jsonb_build_object('heading', $$Màn hình FullView 11 inch$$, 'body', $$Màn hình IPS 11 inch có độ phân giải 1920 × 1200, mật độ 207 ppi và tỷ lệ màn hình so với thân máy khoảng 85% theo số liệu phòng thí nghiệm Huawei. Tấm nền hỗ trợ cảm ứng đa điểm tối đa 10 điểm. Độ sáng công bố là 400 nit; khả năng nhìn ngoài trời phụ thuộc điều kiện ánh sáng xung quanh.$$),
         jsonb_build_object('heading', $$Thân máy và hệ thống âm thanh$$, 'body', $$Thân máy kim loại có kích thước khoảng 252,3 × 163,8 × 6,9mm và khối lượng khoảng 475g. Bốn loa được tinh chỉnh bằng công nghệ HUAWEI Histen 9.0. Bút HUAWEI M-Pen lite tương thích khi mua đúng phiên bản bộ sản phẩm có bút; không mặc định xem bút là phụ kiện đi kèm mọi gói bán.$$),
         jsonb_build_object('heading', $$Pin và phụ kiện sạc$$, 'body', $$Pin có dung lượng điển hình 7.700mAh và hỗ trợ sạc nhanh 22,5W theo thông tin Huawei. Cổng USB-C dùng để sạc và kết nối phụ kiện tương thích. Thời lượng pin thực tế thay đổi theo nội dung xem, độ sáng, kết nối mạng và ứng dụng đang chạy.$$)),
        (529,
         jsonb_build_object('heading', $$Màn hình nhám chống phản sáng$$, 'body', $$Màn hình 11 inch có độ phân giải 1920 × 1200 và tần số quét tối đa 90Hz. Phiên bản Matte dùng bề mặt nhám khuếch tán ánh sáng phản chiếu; OPPO mô tả thiết kế này nhằm giảm lóa khi có nguồn sáng xung quanh. Cảm nhận phụ thuộc vị trí sử dụng và điều kiện ánh sáng.$$),
         jsonb_build_object('heading', $$Bộ nhớ và âm thanh$$, 'body', $$Phiên bản Wi-Fi được OPPO Việt Nam niêm yết với RAM 4GB và bộ nhớ trong 128GB. Máy có bốn loa, phù hợp phát nội dung đa phương tiện qua loa tích hợp. Dung lượng bộ nhớ khả dụng thấp hơn mức danh nghĩa do hệ điều hành và ứng dụng cài sẵn sử dụng một phần bộ nhớ.$$),
         jsonb_build_object('heading', $$Pin và thiết kế$$, 'body', $$Pin có dung lượng điển hình tương đương 9.340mAh và hỗ trợ sạc nhanh SUPERVOOC tối đa 33W khi dùng bộ sạc tương thích. Thân máy dày khoảng 7,39mm; bản màn hình nhám nặng khoảng 527g. Cáp dữ liệu USB có trong hộp theo trang thông số OPPO Việt Nam.$$)),
        (532,
         jsonb_build_object('heading', $$Màn hình 11 inch và cấu hình$$, 'body', $$Màn hình IPS 11 inch có độ phân giải 1920 × 1200, mật độ 207 ppi và tần số quét 90Hz, có thể chuyển giữa 90Hz và 60Hz. Chip Snapdragon 680 dùng CPU tám nhân. Phiên bản Wi-Fi trong danh sách HONOR có cấu hình 4GB RAM và 128GB bộ nhớ trong.$$),
         jsonb_build_object('heading', $$Âm thanh và sử dụng gia đình$$, 'body', $$HONOR trang bị bốn loa công suất lớn và các tính năng HONOR Kids. Màn hình có các công nghệ Eye Comfort của hãng, gồm chế độ eBook và điều chỉnh độ sáng động. Những tính năng phần mềm và nội dung dành cho trẻ em phụ thuộc phiên bản hệ điều hành và khu vực phân phối.$$),
         jsonb_build_object('heading', $$Pin, kết nối và kích thước$$, 'body', $$Pin có dung lượng điển hình 10.100mAh, dung lượng định mức 10.000mAh. Bản Wi-Fi nặng khoảng 499g, thân máy dày 7,25mm và hỗ trợ Wi-Fi 5 cùng Bluetooth 5.0 theo bảng thông số HONOR. Thời lượng sử dụng thực tế thay đổi tùy độ sáng màn hình, mạng và tác vụ.$$))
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
