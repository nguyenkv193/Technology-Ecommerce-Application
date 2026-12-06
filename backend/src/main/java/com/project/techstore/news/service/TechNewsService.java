package com.project.techstore.news.service;

import com.project.techstore.common.exception.AppException;
import com.project.techstore.common.exception.ErrorCode;
import com.project.techstore.common.dto.PageResponse;
import com.project.techstore.news.dto.TechNewsDetailResponse;
import com.project.techstore.news.dto.TechNewsResponse;
import com.project.techstore.news.entity.TechNews;
import com.project.techstore.news.repository.TechNewsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TechNewsService {

    private final TechNewsRepository techNewsRepository;

    @Transactional(readOnly = true)
    public PageResponse<TechNewsResponse> getPublishedNews(String categoryTag, String keyword, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 40);
        Page<TechNews> result = techNewsRepository.searchPublished(
                StringUtils.hasText(categoryTag) ? categoryTag.trim() : null,
                StringUtils.hasText(keyword) ? keyword.trim() : null,
                PageRequest.of(safePage, safeSize)
        );
        return PageResponse.of(result.map(this::toSummaryResponse));
    }

    @Transactional(readOnly = true)
    public List<TechNewsResponse> getFeaturedNews() {
        return techNewsRepository.findTop5ByIsPublishedTrueOrderByPublishedAtDescIdDesc()
                .stream()
                .map(this::toSummaryResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> getCategoryTags() {
        return techNewsRepository.findDistinctPublishedCategoryTags();
    }

    @Transactional
    public TechNewsDetailResponse getNewsDetailBySlug(String slug) {
        TechNews news = techNewsRepository.findBySlugAndIsPublishedTrue(slug)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy bài viết tin tức"));

        news.setViewCount((news.getViewCount() == null ? 0L : news.getViewCount()) + 1L);
        techNewsRepository.save(news);

        return TechNewsDetailResponse.builder()
                .id(news.getId())
                .title(news.getTitle())
                .slug(news.getSlug())
                .summary(news.getSummary())
                .contentHtml(news.getContentHtml())
                .thumbnailUrl(news.getThumbnailUrl())
                .sourceName(news.getSourceName())
                .sourceUrl(news.getSourceUrl())
                .categoryTag(news.getCategoryTag())
                .publishedAt(news.getPublishedAt())
                .viewCount(news.getViewCount())
                .relatedNews(findRelatedNews(news))
                .build();
    }

    @Transactional(readOnly = true)
    public PageResponse<TechNewsResponse> getAdminNews(String categoryTag, String keyword, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);
        Page<TechNews> result = techNewsRepository.searchAllForAdmin(
                StringUtils.hasText(categoryTag) ? categoryTag.trim() : null,
                StringUtils.hasText(keyword) ? keyword.trim() : null,
                PageRequest.of(safePage, safeSize)
        );
        return PageResponse.of(result.map(this::toSummaryResponse));
    }

    @Transactional
    public TechNewsResponse togglePublish(Long id) {
        TechNews news = techNewsRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy bài viết với ID: " + id));
        news.setIsPublished(!Boolean.TRUE.equals(news.getIsPublished()));
        return toSummaryResponse(techNewsRepository.save(news));
    }

    @Transactional
    public void deleteNews(Long id) {
        if (!techNewsRepository.existsById(id)) {
            throw new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy bài viết với ID: " + id);
        }
        techNewsRepository.deleteById(id);
    }

    private List<TechNewsResponse> findRelatedNews(TechNews news) {
        Map<Long, TechNews> unique = new LinkedHashMap<>();
        for (TechNews item : techNewsRepository
                .findTop5ByIsPublishedTrueAndCategoryTagAndIdNotOrderByPublishedAtDescIdDesc(news.getCategoryTag(), news.getId())) {
            unique.put(item.getId(), item);
        }
        if (unique.size() < 5) {
            for (TechNews item : techNewsRepository
                    .findTop5ByIsPublishedTrueAndIdNotOrderByPublishedAtDescIdDesc(news.getId())) {
                unique.putIfAbsent(item.getId(), item);
                if (unique.size() >= 5) break;
            }
        }
        return new ArrayList<>(unique.values()).stream().map(this::toSummaryResponse).toList();
    }

    private TechNewsResponse toSummaryResponse(TechNews news) {
        return TechNewsResponse.builder()
                .id(news.getId())
                .title(news.getTitle())
                .slug(news.getSlug())
                .summary(news.getSummary())
                .thumbnailUrl(news.getThumbnailUrl())
                .sourceName(news.getSourceName())
                .sourceUrl(news.getSourceUrl())
                .categoryTag(news.getCategoryTag())
                .publishedAt(news.getPublishedAt())
                .isPublished(news.getIsPublished())
                .viewCount(news.getViewCount())
                .build();
    }
}
