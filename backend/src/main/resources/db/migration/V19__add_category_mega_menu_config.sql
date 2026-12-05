-- Bổ sung cột cấu hình Mega Menu cho bảng categories
ALTER TABLE categories
    ADD COLUMN IF NOT EXISTS mega_menu_config jsonb;

-- Seed cấu hình mặc định cho các danh mục gốc phổ biến (nếu chưa có)
UPDATE categories
SET mega_menu_config = jsonb_build_object(
    'highlights', jsonb_build_array(
        jsonb_build_object('label', 'Điện thoại 5G', 'keyword', '5G', 'iconKey', 'wifi'),
        jsonb_build_object('label', 'Galaxy / Apple AI', 'keyword', 'AI', 'iconKey', 'sparkles'),
        jsonb_build_object('label', 'Điện thoại gập', 'keyword', 'Fold', 'iconKey', 'smartphone'),
        jsonb_build_object('label', 'Gaming Phone', 'keyword', 'Gaming', 'iconKey', 'gamepad'),
        jsonb_build_object('label', 'Titan Tự Nhiên', 'keyword', 'Titan', 'iconKey', 'gem')
    ),
    'promoBanner', jsonb_build_object(
        'tag', 'HOT FLAGSHIP',
        'title', 'iPhone 16 Pro Max Titan',
        'subtitle', 'Camera 48MP, Chip A18 Pro',
        'imageUrl', 'https://images.unsplash.com/photo-1695048133142-1a20484d2569?auto=format&fit=crop&w=600&q=80',
        'link', '/products/1'
    )
)
WHERE mega_menu_config IS NULL
  AND (slug ILIKE '%dien-thoai%' OR name ILIKE '%điện thoại%');

UPDATE categories
SET mega_menu_config = jsonb_build_object(
    'highlights', jsonb_build_array(
        jsonb_build_object('label', 'Apple Silicon M3', 'keyword', 'M3', 'iconKey', 'cpu'),
        jsonb_build_object('label', 'Intel Core Ultra AI', 'keyword', 'Ultra', 'iconKey', 'zap'),
        jsonb_build_object('label', 'Gaming RTX 4070', 'keyword', 'RTX', 'iconKey', 'gamepad'),
        jsonb_build_object('label', 'OLED 240Hz', 'keyword', 'OLED', 'iconKey', 'monitor'),
        jsonb_build_object('label', 'Ultrabook nhẹ', 'keyword', 'Zenbook', 'iconKey', 'laptop')
    ),
    'promoBanner', jsonb_build_object(
        'tag', 'BÁN CHẠY SỐ 1',
        'title', 'MacBook Pro 14 M3 Pro',
        'subtitle', 'Apple M3 Pro 11-Core, pin 18h liên tục',
        'imageUrl', 'https://images.unsplash.com/photo-1517336714731-489689fd1ca8?auto=format&fit=crop&w=600&q=80',
        'link', '/products/3'
    )
)
WHERE mega_menu_config IS NULL
  AND (slug ILIKE '%laptop%' OR name ILIKE '%laptop%');

UPDATE categories
SET mega_menu_config = jsonb_build_object(
    'highlights', jsonb_build_array(
        jsonb_build_object('label', 'iPad Pro M4 OLED', 'keyword', 'M4', 'iconKey', 'tablet'),
        jsonb_build_object('label', 'Tablet Kèm Bút', 'keyword', 'Tab', 'iconKey', 'pen'),
        jsonb_build_object('label', 'Màn hình lớn 13"', 'keyword', '13', 'iconKey', 'monitor'),
        jsonb_build_object('label', 'Học tập & Giải trí', 'keyword', 'Air', 'iconKey', 'sparkles')
    ),
    'promoBanner', jsonb_build_object(
        'tag', 'SIÊU MỎNG 5.1MM',
        'title', 'iPad Pro M4 OLED 2024',
        'subtitle', 'Màn hình Tandem OLED đầu tiên',
        'imageUrl', 'https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?auto=format&fit=crop&w=600&q=80',
        'link', '/products/5'
    )
)
WHERE mega_menu_config IS NULL
  AND (slug ILIKE '%may-tinh-bang%' OR slug ILIKE '%tablet%' OR name ILIKE '%máy tính bảng%');

UPDATE categories
SET mega_menu_config = jsonb_build_object(
    'highlights', jsonb_build_array(
        jsonb_build_object('label', 'Chống ồn ANC', 'keyword', 'ANC', 'iconKey', 'headphones'),
        jsonb_build_object('label', 'Spatial Audio', 'keyword', 'AirPods', 'iconKey', 'music'),
        jsonb_build_object('label', 'Loa Bluetooth', 'keyword', 'Loa', 'iconKey', 'speaker'),
        jsonb_build_object('label', 'Tai nghe Gaming', 'keyword', 'Gaming', 'iconKey', 'gamepad')
    ),
    'promoBanner', jsonb_build_object(
        'tag', 'CHỐNG ỒN ĐỈNH CAO',
        'title', 'Sony WH-1000XM5 Wireless',
        'subtitle', '8 micro khử ồn tự động, Hi-Res LDAC',
        'imageUrl', 'https://images.unsplash.com/photo-1618366712010-f4ae9c647dcb?auto=format&fit=crop&w=600&q=80',
        'link', '/products/6'
    )
)
WHERE mega_menu_config IS NULL
  AND (slug ILIKE '%am-thanh%' OR slug ILIKE '%tai-nghe%' OR name ILIKE '%âm thanh%');

UPDATE categories
SET mega_menu_config = jsonb_build_object(
    'highlights', jsonb_build_array(
        jsonb_build_object('label', 'RTX 4090 OC', 'keyword', 'RTX', 'iconKey', 'cpu'),
        jsonb_build_object('label', 'MX Master 3S', 'keyword', 'MX', 'iconKey', 'mouse'),
        jsonb_build_object('label', 'Phím cơ Quiet', 'keyword', 'Mechanical', 'iconKey', 'keyboard'),
        jsonb_build_object('label', 'Apple Watch', 'keyword', 'Watch', 'iconKey', 'watch'),
        jsonb_build_object('label', 'Sạc nhanh GaN', 'keyword', 'GaN', 'iconKey', 'zap')
    ),
    'promoBanner', jsonb_build_object(
        'tag', 'TỐI THƯỢNG AI',
        'title', 'ROG Strix RTX 4090 24GB',
        'subtitle', 'Kiến trúc Ada Lovelace, 24GB GDDR6X',
        'imageUrl', 'https://images.unsplash.com/photo-1587202372775-e229f172b9d7?auto=format&fit=crop&w=600&q=80',
        'link', '/products/11'
    )
)
WHERE mega_menu_config IS NULL
  AND (slug ILIKE '%linh-kien%' OR slug ILIKE '%phu-kien%' OR name ILIKE '%linh kiện%');
