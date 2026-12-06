package com.project.techstore.news.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TechNewsResponse {
    private Long id;
    private String title;
    private String slug;
    private String summary;
    private String thumbnailUrl;
    private String sourceName;
    private String sourceUrl;
    private String categoryTag;
    private LocalDateTime publishedAt;
    private Boolean isPublished;
    private Long viewCount;
}
