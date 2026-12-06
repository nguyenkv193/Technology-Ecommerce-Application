package com.project.techstore.category.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Cấu hình hiển thị Mega Menu cho Danh mục")
public class CategoryMegaMenuConfig {

    @Schema(description = "Danh sách phân loại đặc sắc")
    private List<HighlightItem> highlights;

    @Schema(description = "Banner / Card nổi bật góc dưới phải của danh mục")
    private PromoBanner promoBanner;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HighlightItem {
        private String label;
        private String keyword;
        private String iconKey;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PromoBanner {
        private String tag;
        private String title;
        private String subtitle;
        private String imageUrl;
        private String link;
    }
}
