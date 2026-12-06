-- =========================================================
-- FLYWAY MIGRATION V17: SEED BOTTOM_CARD PROMO BANNERS
-- =========================================================

INSERT INTO banners (title, image_url, mobile_image_url, link_url, target_type, position, display_order, status)
SELECT v.title, v.image_url, NULL, '#', '_self', 'BOTTOM_CARD', v.display_order, 'ACTIVE'
FROM (
    VALUES
        ('Hệ sinh thái Apple — MacBook, iPhone, iPad chính hãng', '/banners/promo-apple.jpg', 1),
        ('Góc Gaming ROG & Màn hình tần số quét cao', '/banners/promo-gaming.jpg', 2),
        ('Tai nghe chống ồn & Loa không dây cao cấp', '/banners/promo-audio.jpg', 3)
) AS v(title, image_url, display_order)
WHERE NOT EXISTS (
    SELECT 1 FROM banners WHERE position = 'BOTTOM_CARD'
);
