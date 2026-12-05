CREATE TABLE IF NOT EXISTS tech_news (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    slug VARCHAR(550) NOT NULL UNIQUE,
    summary TEXT,
    content_html TEXT,
    thumbnail_url VARCHAR(1000),
    source_name VARCHAR(100) NOT NULL,
    source_url VARCHAR(1000) NOT NULL UNIQUE,
    category_tag VARCHAR(100) NOT NULL DEFAULT 'Công nghệ',
    published_at TIMESTAMP,
    is_published BOOLEAN NOT NULL DEFAULT TRUE,
    view_count BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_tech_news_published_at ON tech_news (is_published, published_at DESC);
CREATE INDEX IF NOT EXISTS idx_tech_news_category_tag ON tech_news (category_tag);
