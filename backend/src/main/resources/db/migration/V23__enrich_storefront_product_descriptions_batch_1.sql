-- Enrich user-facing product descriptions from official product specifications.
-- Source pages:
-- iPad (A16): https://www.apple.com/ipad-11/specs/
-- Signature M650: https://support.logi.com/hc/en-gb/articles/4414473810583-Getting-Started-Signature-M650
-- Apple Watch SE 3: https://support.apple.com/vi-vn/125094
-- Archer AX12: https://www.tp-link.com/vn/home-networking/wifi-router/archer-ax12/

WITH descriptions(product_id, description) AS (
    VALUES
        (306, $$iPad (A16) bản Wi-Fi có màn hình Liquid Retina 11 inch, chip A16 với CPU 5 lõi và GPU 4 lõi, cùng Touch ID. Máy trang bị camera trước 12 MP đặt theo cạnh ngang hỗ trợ Center Stage, camera sau 12 MP, Wi-Fi 6, Bluetooth 5.3 và cổng USB-C.$$),
        (359, $$TP-Link Archer AX12 là router Wi-Fi 6 băng tần kép chuẩn AX1500. Theo thông số của TP-Link, tốc độ kết nối không dây tối đa là 1.201 Mbps ở băng tần 5 GHz và 300 Mbps ở 2,4 GHz; thiết bị có bốn ăng-ten ngoài cùng một cổng WAN và ba cổng LAN Gigabit.$$),
        (436, $$Logitech Signature M650 là chuột không dây kết nối bằng Bluetooth Low Energy hoặc đầu thu Logi Bolt. Chuột có bánh xe SmartWheel, hai nút cạnh có thể tùy chỉnh và cảm biến quang học độ phân giải tối đa 4.000 DPI; hãng công bố thời lượng pin lên đến 24 tháng với một pin AA.$$),
        (453, $$Apple Watch SE 3 (GPS) có vỏ nhôm, chip S10 và màn hình Retina Luôn Bật. Đồng hồ hỗ trợ theo dõi nhịp tim, nhiệt độ, giấc ngủ và các bài tập; Apple công bố thời lượng pin lên đến 18 giờ trong điều kiện sử dụng thông thường và khả năng chống nước ở độ sâu 50 mét.$$)
),
sections(product_id, section_1, section_2, section_3) AS (
    VALUES
        (306,
         jsonb_build_object('heading', $$Màn hình Liquid Retina và chip A16$$, 'body', $$Màn hình Liquid Retina 11 inch dùng tấm nền IPS, có độ phân giải 2360 × 1640 ở mật độ 264 ppi, hỗ trợ True Tone và độ sáng tối đa 500 nit. Chip A16 gồm CPU 5 lõi, GPU 4 lõi và Neural Engine 16 lõi. iPad hỗ trợ Apple Pencil (USB-C) và Apple Pencil thế hệ 1 khi dùng bộ tiếp hợp USB-C sang Apple Pencil.$$),
         jsonb_build_object('heading', $$Camera và gọi video$$, 'body', $$Camera trước 12 MP đặt theo cạnh ngang hỗ trợ Center Stage, tính năng tự điều chỉnh khung hình khi gọi video. Camera sau 12 MP có thể quay video 4K ở tốc độ tối đa 60 hình/giây. Máy cũng có loa stereo theo chiều ngang và hai micro dùng cho cuộc gọi, ghi âm và quay video.$$),
         jsonb_build_object('heading', $$Kết nối và thời lượng pin$$, 'body', $$Phiên bản Wi-Fi hỗ trợ Wi-Fi 6 và Bluetooth 5.3. Cổng USB-C dùng để sạc, xuất DisplayPort và truyền dữ liệu theo chuẩn USB 2.0 với tốc độ tối đa 480 Mb/s. Apple công bố pin cho thời gian lướt web bằng Wi-Fi hoặc xem video lên đến 10 giờ; thời lượng thực tế thay đổi theo cách sử dụng.$$)),
        (359,
         jsonb_build_object('heading', $$Wi-Fi 6 hai băng tần AX1500$$, 'body', $$Archer AX12 phát trên hai băng tần: mức tốc độ liên kết tối đa được công bố là 1.201 Mbps ở 5 GHz và 300 Mbps ở 2,4 GHz. Đây là tốc độ lý thuyết theo chuẩn không dây; tốc độ thực tế phụ thuộc gói Internet, thiết bị kết nối, vật cản và mức nhiễu trong môi trường.$$),
         jsonb_build_object('heading', $$Ăng-ten ngoài và khả năng kết nối nhiều thiết bị$$, 'body', $$Bốn ăng-ten ngoài kết hợp Beamforming để hướng tín hiệu về phía thiết bị kết nối. Router hỗ trợ OFDMA và MU-MIMO của Wi-Fi 6, giúp trao đổi dữ liệu với nhiều thiết bị tương thích trong cùng mạng. Phạm vi và chất lượng phủ sóng thực tế thay đổi theo vị trí lắp đặt và cấu trúc không gian.$$),
         jsonb_build_object('heading', $$Cổng mạng và quản lý$$, 'body', $$Thiết bị có một cổng WAN Gigabit để nối modem và ba cổng LAN Gigabit để kết nối có dây với máy tính, TV hoặc thiết bị mạng khác. Archer AX12 hỗ trợ mã hóa WPA3, mạng khách trên cả hai băng tần và cấu hình qua ứng dụng TP-Link Tether hoặc giao diện web.$$)),
        (436,
         jsonb_build_object('heading', $$SmartWheel cho thao tác cuộn linh hoạt$$, 'body', $$Bánh xe SmartWheel chuyển giữa cuộn từng dòng để đọc hoặc thao tác chính xác và cuộn nhanh để di chuyển qua trang web, tài liệu dài. Logitech cũng hướng dẫn thao tác cuộn ngang bằng cách giữ một nút cạnh trong khi xoay bánh xe.$$),
         jsonb_build_object('heading', $$Nút cạnh có thể tùy chỉnh$$, 'body', $$Các nút cạnh hỗ trợ quay lại và tiến tới khi duyệt trang hoặc tài liệu. Có thể gán chức năng khác cho nút bằng phần mềm Logi Options+, tùy hệ điều hành và ứng dụng đang sử dụng. Cảm biến quang học của M650 có độ phân giải tối đa 4.000 DPI theo thông số hỗ trợ của Logitech.$$),
         jsonb_build_object('heading', $$Kết nối không dây và pin AA$$, 'body', $$M650 kết nối qua Bluetooth Low Energy hoặc đầu thu USB Logi Bolt. Chuột dùng một pin AA; Logitech công bố thời lượng sử dụng dự kiến lên đến 24 tháng. Thời lượng thực tế thay đổi theo pin, cách sử dụng và điều kiện kết nối.$$)),
        (453,
         jsonb_build_object('heading', $$Màn hình luôn bật và chip S10$$, 'body', $$Apple Watch SE 3 sử dụng màn hình Retina Luôn Bật công nghệ OLED LTPO, độ sáng tối đa 1.000 nit và mặt kính Ion-X. Chip S10 có bộ xử lý lõi kép 64-bit, Neural Engine 4 lõi và bộ nhớ trong 64 GB. Dòng này có cỡ vỏ 40 mm và 44 mm; cần chọn đúng cỡ và dây theo biến thể của sản phẩm.$$),
         jsonb_build_object('heading', $$Theo dõi sức khỏe và hoạt động$$, 'body', $$Đồng hồ có cảm biến nhịp tim quang học thế hệ thứ hai, cảm biến nhiệt độ, la bàn và cao độ kế luôn bật. Các tính năng phần mềm gồm theo dõi giấc ngủ, điểm số giấc ngủ, thông báo nhịp tim cao hoặc thấp, thông báo nhịp không đều và nhiều chế độ tập luyện. Những tính năng này cung cấp dữ liệu theo dõi, không thay thế chẩn đoán y tế.$$),
         jsonb_build_object('heading', $$Pin, sạc và khả năng chống nước$$, 'body', $$Apple công bố thời lượng pin lên đến 18 giờ khi sử dụng thông thường và hỗ trợ sạc nhanh; thời gian thực tế phụ thuộc cách dùng và điều kiện sạc. Đồng hồ chống nước ở độ sâu 50 mét theo ISO 22810:2010, phù hợp cho bơi ở vùng nước nông. Apple khuyến cáo không dùng để lặn bình khí hoặc các hoạt động dưới nước tốc độ cao.$$))
)
UPDATE products p
SET description = d.description,
    updated_at = NOW()
FROM descriptions d
WHERE p.id = d.product_id;

WITH sections(product_id, section_1, section_2, section_3) AS (
    VALUES
        (306,
         jsonb_build_object('heading', $$Màn hình Liquid Retina và chip A16$$, 'body', $$Màn hình Liquid Retina 11 inch dùng tấm nền IPS, có độ phân giải 2360 × 1640 ở mật độ 264 ppi, hỗ trợ True Tone và độ sáng tối đa 500 nit. Chip A16 gồm CPU 5 lõi, GPU 4 lõi và Neural Engine 16 lõi. iPad hỗ trợ Apple Pencil (USB-C) và Apple Pencil thế hệ 1 khi dùng bộ tiếp hợp USB-C sang Apple Pencil.$$),
         jsonb_build_object('heading', $$Camera và gọi video$$, 'body', $$Camera trước 12 MP đặt theo cạnh ngang hỗ trợ Center Stage, tính năng tự điều chỉnh khung hình khi gọi video. Camera sau 12 MP có thể quay video 4K ở tốc độ tối đa 60 hình/giây. Máy cũng có loa stereo theo chiều ngang và hai micro dùng cho cuộc gọi, ghi âm và quay video.$$),
         jsonb_build_object('heading', $$Kết nối và thời lượng pin$$, 'body', $$Phiên bản Wi-Fi hỗ trợ Wi-Fi 6 và Bluetooth 5.3. Cổng USB-C dùng để sạc, xuất DisplayPort và truyền dữ liệu theo chuẩn USB 2.0 với tốc độ tối đa 480 Mb/s. Apple công bố pin cho thời gian lướt web bằng Wi-Fi hoặc xem video lên đến 10 giờ; thời lượng thực tế thay đổi theo cách sử dụng.$$)),
        (359,
         jsonb_build_object('heading', $$Wi-Fi 6 hai băng tần AX1500$$, 'body', $$Archer AX12 phát trên hai băng tần: mức tốc độ liên kết tối đa được công bố là 1.201 Mbps ở 5 GHz và 300 Mbps ở 2,4 GHz. Đây là tốc độ lý thuyết theo chuẩn không dây; tốc độ thực tế phụ thuộc gói Internet, thiết bị kết nối, vật cản và mức nhiễu trong môi trường.$$),
         jsonb_build_object('heading', $$Ăng-ten ngoài và khả năng kết nối nhiều thiết bị$$, 'body', $$Bốn ăng-ten ngoài kết hợp Beamforming để hướng tín hiệu về phía thiết bị kết nối. Router hỗ trợ OFDMA và MU-MIMO của Wi-Fi 6, giúp trao đổi dữ liệu với nhiều thiết bị tương thích trong cùng mạng. Phạm vi và chất lượng phủ sóng thực tế thay đổi theo vị trí lắp đặt và cấu trúc không gian.$$),
         jsonb_build_object('heading', $$Cổng mạng và quản lý$$, 'body', $$Thiết bị có một cổng WAN Gigabit để nối modem và ba cổng LAN Gigabit để kết nối có dây với máy tính, TV hoặc thiết bị mạng khác. Archer AX12 hỗ trợ mã hóa WPA3, mạng khách trên cả hai băng tần và cấu hình qua ứng dụng TP-Link Tether hoặc giao diện web.$$)),
        (436,
         jsonb_build_object('heading', $$SmartWheel cho thao tác cuộn linh hoạt$$, 'body', $$Bánh xe SmartWheel chuyển giữa cuộn từng dòng để đọc hoặc thao tác chính xác và cuộn nhanh để di chuyển qua trang web, tài liệu dài. Logitech cũng hướng dẫn thao tác cuộn ngang bằng cách giữ một nút cạnh trong khi xoay bánh xe.$$),
         jsonb_build_object('heading', $$Nút cạnh có thể tùy chỉnh$$, 'body', $$Các nút cạnh hỗ trợ quay lại và tiến tới khi duyệt trang hoặc tài liệu. Có thể gán chức năng khác cho nút bằng phần mềm Logi Options+, tùy hệ điều hành và ứng dụng đang sử dụng. Cảm biến quang học của M650 có độ phân giải tối đa 4.000 DPI theo thông số hỗ trợ của Logitech.$$),
         jsonb_build_object('heading', $$Kết nối không dây và pin AA$$, 'body', $$M650 kết nối qua Bluetooth Low Energy hoặc đầu thu USB Logi Bolt. Chuột dùng một pin AA; Logitech công bố thời lượng sử dụng dự kiến lên đến 24 tháng. Thời lượng thực tế thay đổi theo pin, cách sử dụng và điều kiện kết nối.$$)),
        (453,
         jsonb_build_object('heading', $$Màn hình luôn bật và chip S10$$, 'body', $$Apple Watch SE 3 sử dụng màn hình Retina Luôn Bật công nghệ OLED LTPO, độ sáng tối đa 1.000 nit và mặt kính Ion-X. Chip S10 có bộ xử lý lõi kép 64-bit, Neural Engine 4 lõi và bộ nhớ trong 64 GB. Dòng này có cỡ vỏ 40 mm và 44 mm; cần chọn đúng cỡ và dây theo biến thể của sản phẩm.$$),
         jsonb_build_object('heading', $$Theo dõi sức khỏe và hoạt động$$, 'body', $$Đồng hồ có cảm biến nhịp tim quang học thế hệ thứ hai, cảm biến nhiệt độ, la bàn và cao độ kế luôn bật. Các tính năng phần mềm gồm theo dõi giấc ngủ, điểm số giấc ngủ, thông báo nhịp tim cao hoặc thấp, thông báo nhịp không đều và nhiều chế độ tập luyện. Những tính năng này cung cấp dữ liệu theo dõi, không thay thế chẩn đoán y tế.$$),
         jsonb_build_object('heading', $$Pin, sạc và khả năng chống nước$$, 'body', $$Apple công bố thời lượng pin lên đến 18 giờ khi sử dụng thông thường và hỗ trợ sạc nhanh; thời gian thực tế phụ thuộc cách dùng và điều kiện sạc. Đồng hồ chống nước ở độ sâu 50 mét theo ISO 22810:2010, phù hợp cho bơi ở vùng nước nông. Apple khuyến cáo không dùng để lặn bình khí hoặc các hoạt động dưới nước tốc độ cao.$$))
)
UPDATE product_storefront_contents psc
SET content = jsonb_set(
        psc.content,
        '{storySections}',
        jsonb_build_array(
            COALESCE(psc.content->'storySections'->0, '{}'::jsonb) || sections.section_1,
            sections.section_2,
            sections.section_3
        ),
        TRUE
    ),
    updated_at = NOW()
FROM sections
WHERE psc.product_id = sections.product_id;
