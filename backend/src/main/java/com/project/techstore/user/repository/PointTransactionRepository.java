package com.project.techstore.user.repository;

import com.project.techstore.user.entity.PointTransaction;
import com.project.techstore.user.entity.PointTransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PointTransactionRepository extends JpaRepository<PointTransaction, Long> {

    List<PointTransaction> findTop50ByUserIdOrderByCreatedAtDesc(Long userId);

    boolean existsByOrderIdAndType(Long orderId, PointTransactionType type);
}
