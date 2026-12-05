package com.project.techstore.news.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TechNewsCrawlSummary {
    private int fetchedCount;
    private int savedCount;
    private int skippedCount;
    private int errorCount;
}
