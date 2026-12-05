package com.project.techstore.news.service;

import com.project.techstore.news.dto.TechNewsCrawlSummary;
import com.project.techstore.news.entity.TechNews;
import com.project.techstore.news.repository.TechNewsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.parser.Parser;
import org.jsoup.safety.Safelist;
import org.jsoup.select.Elements;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class TechNewsCrawlerService {

    private static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";

    private static final int MAX_ITEMS_PER_SOURCE = 35;

    private static final Safelist CONTENT_SAFELIST = Safelist.relaxed()
            .addTags("figure", "figcaption")
            .addAttributes("img", "src", "alt", "title");

    private record RssSource(String name, String rssUrl, String contentSelector) {}

    private static final List<RssSource> SOURCES = List.of(
            new RssSource("VnExpress Số hóa", "https://vnexpress.net/rss/so-hoa.rss", "article.fck_detail"),
            new RssSource("VnExpress Khoa học", "https://vnexpress.net/rss/khoa-hoc.rss", "article.fck_detail"),
            new RssSource("Thanh Niên Công nghệ", "https://thanhnien.vn/rss/cong-nghe.rss", "div.detail-content"),
            new RssSource("Thanh Niên Xu hướng", "https://thanhnien.vn/rss/cong-nghe/xu-huong.rss", "div.detail-content"),
            new RssSource("Tuổi Trẻ Công nghệ", "https://tuoitre.vn/rss/cong-nghe.rss", "div.detail-content"),
            new RssSource("Tuổi Trẻ Nhịp sống số", "https://tuoitre.vn/rss/nhip-song-so.rss", "div.detail-content"),
            new RssSource("VietnamNet Công nghệ", "https://vietnamnet.vn/rss/cong-nghe.rss", "div.maincontent"),
            new RssSource("VietnamNet TT&TT", "https://vietnamnet.vn/rss/thong-tin-truyen-thong.rss", "div.maincontent"),
            new RssSource("Znews Công nghệ", "https://znews.vn/rss/cong-nghe.rss", "div.the-article-body"),
            new RssSource("VTC News Công nghệ", "https://vtcnews.vn/rss/khoa-hoc-cong-nghe.rss", "div.edittor-content")
    );

    private final TechNewsRepository techNewsRepository;

    @Scheduled(fixedDelay = 7200000, initialDelay = 15000)
    public void scheduledCrawl() {
        log.info("Bắt đầu batch crawl tin tức công nghệ định kỳ...");
        TechNewsCrawlSummary summary = crawlAllSources();
        log.info("Hoàn tất batch crawl tin tức: fetched={}, saved={}, skipped={}, errors={}",
                summary.getFetchedCount(), summary.getSavedCount(), summary.getSkippedCount(), summary.getErrorCount());
    }

    public TechNewsCrawlSummary crawlAllSources() {
        int fetched = 0;
        int saved = 0;
        int skipped = 0;
        int errors = 0;

        for (RssSource source : SOURCES) {
            try {
                Document rssDoc = Jsoup.connect(source.rssUrl())
                        .userAgent(USER_AGENT)
                        .timeout(8000)
                        .parser(Parser.xmlParser())
                        .get();

                Elements items = rssDoc.select("item");
                int count = 0;
                for (Element item : items) {
                    if (count >= MAX_ITEMS_PER_SOURCE) break;
                    count++;
                    fetched++;

                    String title = cleanText(item.selectFirst("title") != null ? item.selectFirst("title").text() : "");
                    String link = cleanText(item.selectFirst("link") != null ? item.selectFirst("link").text() : "");
                    if (!StringUtils.hasText(title) || !StringUtils.hasText(link)) {
                        skipped++;
                        continue;
                    }
                    if (techNewsRepository.existsBySourceUrl(link)) {
                        skipped++;
                        continue;
                    }

                    String rawDesc = item.selectFirst("description") != null ? item.selectFirst("description").text() : "";
                    String thumbnailUrl = extractThumbnail(item, rawDesc);
                    String summary = extractSummary(rawDesc);
                    LocalDateTime publishedAt = parsePubDate(item.selectFirst("pubDate") != null ? item.selectFirst("pubDate").text() : "");
                    String contentHtml = fetchArticleContent(link, source.contentSelector());
                    if (!StringUtils.hasText(contentHtml) && StringUtils.hasText(summary)) {
                        contentHtml = "<p>" + org.jsoup.nodes.Entities.escape(summary) + "</p>";
                    }

                    TechNews news = TechNews.builder()
                            .title(title)
                            .slug(buildUniqueSlug(title))
                            .summary(summary)
                            .contentHtml(contentHtml)
                            .thumbnailUrl(thumbnailUrl)
                            .sourceName(source.name())
                            .sourceUrl(link)
                            .categoryTag(detectCategoryTag(title, summary))
                            .publishedAt(publishedAt)
                            .isPublished(true)
                            .viewCount(0L)
                            .build();

                    techNewsRepository.save(news);
                    saved++;
                }
            } catch (Exception e) {
                errors++;
                log.warn("Không thể crawl RSS từ {}: {}", source.name(), e.getMessage());
            }
        }

        return TechNewsCrawlSummary.builder()
                .fetchedCount(fetched)
                .savedCount(saved)
                .skippedCount(skipped)
                .errorCount(errors)
                .build();
    }

    private String fetchArticleContent(String articleUrl, String selector) {
        try {
            Document doc = Jsoup.connect(articleUrl)
                    .userAgent(USER_AGENT)
                    .timeout(5000)
                    .get();

            Element container = doc.selectFirst(selector);
            if (container == null) {
                container = doc.selectFirst("article");
            }
            if (container == null) {
                return "";
            }

            container.select("script, style, iframe, .box-tinlienquan, .related-news, .ads, .author_mail").remove();
            for (Element img : container.select("img")) {
                String dataSrc = img.attr("data-src");
                if (!StringUtils.hasText(dataSrc)) {
                    dataSrc = img.attr("data-original");
                }
                if (StringUtils.hasText(dataSrc) && (!StringUtils.hasText(img.attr("src")) || img.attr("src").startsWith("data:"))) {
                    img.attr("src", dataSrc);
                }
            }

            return Jsoup.clean(container.html(), articleUrl, CONTENT_SAFELIST);
        } catch (Exception e) {
            log.debug("Không lấy được chi tiết bài {}: {}", articleUrl, e.getMessage());
            return "";
        }
    }

    private String extractThumbnail(Element item, String rawDesc) {
        Element enclosure = item.selectFirst("enclosure");
        if (enclosure != null && StringUtils.hasText(enclosure.attr("url"))) {
            return enclosure.attr("url").trim();
        }
        if (StringUtils.hasText(rawDesc)) {
            Document descDoc = Jsoup.parseBodyFragment(rawDesc);
            Element img = descDoc.selectFirst("img");
            if (img != null && StringUtils.hasText(img.attr("src"))) {
                return img.attr("src").trim();
            }
        }
        return null;
    }

    private String extractSummary(String rawDesc) {
        if (!StringUtils.hasText(rawDesc)) return "";
        return cleanText(Jsoup.parseBodyFragment(rawDesc).text());
    }

    private LocalDateTime parsePubDate(String rawDate) {
        if (!StringUtils.hasText(rawDate)) return LocalDateTime.now();
        String cleaned = rawDate.replace('\u202F', ' ').replace('\u00A0', ' ').trim();
        try {
            ZonedDateTime zdt = ZonedDateTime.parse(cleaned, DateTimeFormatter.RFC_1123_DATE_TIME);
            return zdt.withZoneSameInstant(ZoneId.of("Asia/Ho_Chi_Minh")).toLocalDateTime();
        } catch (Exception ignored) {
        }
        try {
            DateTimeFormatter tuoitreFmt = DateTimeFormatter.ofPattern("M/d/yyyy h:mm:ss a", Locale.ENGLISH);
            return LocalDateTime.parse(cleaned, tuoitreFmt);
        } catch (Exception ignored) {
        }
        return LocalDateTime.now();
    }

    String detectCategoryTag(String title, String summary) {
        String text = (title + " " + summary).toLowerCase(Locale.ROOT);
        if (text.contains("iphone") || text.contains("samsung") || text.contains("galaxy")
                || text.contains("xiaomi") || text.contains("smartphone") || text.contains("điện thoại")
                || text.contains("ios ") || text.contains("android")) {
            return "Điện thoại";
        }
        if (text.contains("laptop") || text.contains("macbook") || text.contains("windows")
                || text.contains("pc ") || text.contains("chip ") || text.contains("intel")
                || text.contains("amd") || text.contains("nvidia")) {
            return "Laptop";
        }
        if (text.contains("ai ") || text.contains("trí tuệ nhân tạo") || text.contains("chatgpt")
                || text.contains("gemini") || text.contains("openai") || text.contains("robot")) {
            return "AI & Công nghệ";
        }
        if (text.contains("tai nghe") || text.contains("đồng hồ") || text.contains("sạc")
                || text.contains("pin") || text.contains("loa") || text.contains("phụ kiện")) {
            return "Phụ kiện";
        }
        return "Công nghệ";
    }

    private String buildUniqueSlug(String title) {
        String normalized = Normalizer.normalize(title, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");

        if (!StringUtils.hasText(normalized)) {
            normalized = "tin-cong-nghe";
        }
        if (normalized.length() > 140) {
            normalized = normalized.substring(0, 140).replaceAll("-+$", "");
        }

        String candidate = normalized;
        int suffix = 1;
        while (techNewsRepository.existsBySlug(candidate)) {
            candidate = normalized + "-" + suffix++;
        }
        return candidate;
    }

    private String cleanText(String input) {
        if (!StringUtils.hasText(input)) return "";
        return Jsoup.parse(input).text().replaceAll("\\s+", " ").trim();
    }
}
