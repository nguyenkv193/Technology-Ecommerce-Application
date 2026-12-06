package com.project.techstore.chatbot.entity;

import com.project.techstore.common.entity.BaseEntity;
import com.project.techstore.product.entity.Product;
import jakarta.persistence.*;
import lombok.*;

/**
 * Lưu trữ vector embedding đã tính cho từng sản phẩm để phục vụ tìm kiếm ngữ nghĩa (RAG).
 * Giá bán và số lượng tồn kho luôn được truy vấn trực tiếp từ bảng products/product_variants tại thời điểm chat.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "product_embeddings")
public class ProductEmbedding extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false, unique = true)
    private Product product;

    @Column(name = "content_hash", nullable = false, length = 64)
    private String contentHash;

    @Column(name = "document_text", nullable = false, columnDefinition = "TEXT")
    private String documentText;

    @Column(name = "embedding_json", nullable = false, columnDefinition = "TEXT")
    private String embeddingJson;

    @Column(name = "model_name", nullable = false, length = 100)
    private String modelName;
}
