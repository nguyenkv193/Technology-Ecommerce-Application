package com.project.techstore.user.repository;

import com.project.techstore.user.entity.User;
import com.project.techstore.user.entity.AuthProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<User> findByAuthProviderAndProviderSubject(AuthProvider authProvider, String providerSubject);

    @Modifying
    @Query("UPDATE User u SET u.rewardPoints = u.rewardPoints - :points WHERE u.id = :userId AND u.rewardPoints >= :points")
    int decrementRewardPointsIfAvailable(@Param("userId") Long userId, @Param("points") int points);
}
