package com.project.techstore.chatbot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatProductCardDto {

    private Long id;
    private String name;
    private String slug;
    private String brandName;
    private String categoryName;
    private BigDecimal minPrice;
    private BigDecimal originalPrice;
    private Integer totalStock;
    private boolean inStock;
    private String thumbnailUrl;
}
