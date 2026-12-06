package com.project.techstore.chatbot.repository;

import com.project.techstore.chatbot.entity.ProductEmbedding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductEmbeddingRepository extends JpaRepository<ProductEmbedding, Long> {

    Optional<ProductEmbedding> findByProductId(Long productId);

    @Query("SELECT pe FROM ProductEmbedding pe JOIN FETCH pe.product p WHERE p.status = com.project.techstore.product.entity.ProductStatus.ACTIVE")
    List<ProductEmbedding> findAllActiveProductEmbeddings();
}
