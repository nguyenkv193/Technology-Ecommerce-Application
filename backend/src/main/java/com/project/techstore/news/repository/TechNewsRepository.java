package com.project.techstore.news.repository;

import com.project.techstore.news.entity.TechNews;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TechNewsRepository extends JpaRepository<TechNews, Long> {

    boolean existsBySourceUrl(String sourceUrl);

    boolean existsBySlug(String slug);

    Optional<TechNews> findBySlugAndIsPublishedTrue(String slug);

    @Query("""
            SELECT n FROM TechNews n
            WHERE n.isPublished = true
              AND (:categoryTag IS NULL OR :categoryTag = '' OR LOWER(n.categoryTag) = LOWER(:categoryTag))
              AND (:keyword IS NULL OR :keyword = '' OR LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(n.summary) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY n.publishedAt DESC, n.id DESC
            """)
    Page<TechNews> searchPublished(
            @Param("categoryTag") String categoryTag,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    @Query("""
            SELECT n FROM TechNews n
            WHERE (:categoryTag IS NULL OR :categoryTag = '' OR LOWER(n.categoryTag) = LOWER(:categoryTag))
              AND (:keyword IS NULL OR :keyword = '' OR LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY n.publishedAt DESC, n.id DESC
            """)
    Page<TechNews> searchAllForAdmin(
            @Param("categoryTag") String categoryTag,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    List<TechNews> findTop5ByIsPublishedTrueOrderByPublishedAtDescIdDesc();

    List<TechNews> findTop5ByIsPublishedTrueAndCategoryTagAndIdNotOrderByPublishedAtDescIdDesc(String categoryTag, Long id);

    List<TechNews> findTop5ByIsPublishedTrueAndIdNotOrderByPublishedAtDescIdDesc(Long id);

    @Query("SELECT DISTINCT n.categoryTag FROM TechNews n WHERE n.isPublished = true ORDER BY n.categoryTag ASC")
    List<String> findDistinctPublishedCategoryTags();
}
