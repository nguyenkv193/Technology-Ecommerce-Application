package com.project.techstore.news.controller;

import com.project.techstore.common.response.ApiResponse;
import com.project.techstore.common.dto.PageResponse;
import com.project.techstore.news.dto.TechNewsCrawlSummary;
import com.project.techstore.news.dto.TechNewsDetailResponse;
import com.project.techstore.news.dto.TechNewsResponse;
import com.project.techstore.news.service.TechNewsCrawlerService;
import com.project.techstore.news.service.TechNewsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Tech News", description = "Tin tức công nghệ tổng hợp & Batch Crawler")
public class TechNewsController {

    private final TechNewsService techNewsService;
    private final TechNewsCrawlerService techNewsCrawlerService;

    @GetMapping("/news")
    @Operation(summary = "Danh sách tin tức công nghệ đã xuất bản")
    public ResponseEntity<ApiResponse<PageResponse<TechNewsResponse>>> getPublishedNews(
            @RequestParam(required = false) String categoryTag,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                techNewsService.getPublishedNews(categoryTag, keyword, page, size)));
    }

    @GetMapping("/news/featured")
    @Operation(summary = "Top 5 tin tức công nghệ mới nhất")
    public ResponseEntity<ApiResponse<List<TechNewsResponse>>> getFeaturedNews() {
        return ResponseEntity.ok(ApiResponse.success(techNewsService.getFeaturedNews()));
    }

    @GetMapping("/news/categories")
    @Operation(summary = "Danh sách chuyên mục tin tức")
    public ResponseEntity<ApiResponse<List<String>>> getCategoryTags() {
        return ResponseEntity.ok(ApiResponse.success(techNewsService.getCategoryTags()));
    }

    @GetMapping("/news/{slug}")
    @Operation(summary = "Chi tiết bài viết tin tức công nghệ")
    public ResponseEntity<ApiResponse<TechNewsDetailResponse>> getNewsDetail(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.success(techNewsService.getNewsDetailBySlug(slug)));
    }

    @GetMapping("/admin/news")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Admin lấy danh sách toàn bộ bài viết tin tức")
    public ResponseEntity<ApiResponse<PageResponse<TechNewsResponse>>> getAdminNews(
            @RequestParam(required = false) String categoryTag,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                techNewsService.getAdminNews(categoryTag, keyword, page, size)));
    }

    @PostMapping("/admin/news/crawl")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Admin kích hoạt batch crawl tin tức công nghệ ngay")
    public ResponseEntity<ApiResponse<TechNewsCrawlSummary>> triggerCrawl() {
        TechNewsCrawlSummary summary = techNewsCrawlerService.crawlAllSources();
        return ResponseEntity.ok(ApiResponse.success("Đã chạy batch crawl tin tức công nghệ", summary));
    }

    @PatchMapping("/admin/news/{id}/toggle-publish")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Admin ẩn/hiện bài viết tin tức")
    public ResponseEntity<ApiResponse<TechNewsResponse>> togglePublish(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật trạng thái hiển thị", techNewsService.togglePublish(id)));
    }

    @DeleteMapping("/admin/news/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Admin xóa bài viết tin tức")
    public ResponseEntity<ApiResponse<Void>> deleteNews(@PathVariable Long id) {
        techNewsService.deleteNews(id);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa bài viết", null));
    }
}
