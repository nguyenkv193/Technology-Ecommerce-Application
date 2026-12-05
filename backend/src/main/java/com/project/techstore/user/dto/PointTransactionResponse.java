package com.project.techstore.user.dto;

import com.project.techstore.user.entity.PointTransaction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointTransactionResponse {

    private Long id;
    private Long orderId;
    private Integer pointsDelta;
    private String type;
    private String description;
    private Instant createdAt;

    public static PointTransactionResponse from(PointTransaction tx) {
        if (tx == null) return null;
        return PointTransactionResponse.builder()
                .id(tx.getId())
                .orderId(tx.getOrderId())
                .pointsDelta(tx.getPointsDelta())
                .type(tx.getType() != null ? tx.getType().name() : null)
                .description(tx.getDescription())
                .createdAt(tx.getCreatedAt())
                .build();
    }
}
