package com.project.techstore.news.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TechNewsDetailResponse {
    private Long id;
    private String title;
    private String slug;
    private String summary;
    private String contentHtml;
    private String thumbnailUrl;
    private String sourceName;
    private String sourceUrl;
    private String categoryTag;
    private LocalDateTime publishedAt;
    private Long viewCount;
    private List<TechNewsResponse> relatedNews;
}
