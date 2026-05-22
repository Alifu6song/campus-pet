package com.campuspets.repository;

import com.campuspets.domain.KnowledgeArticle;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KnowledgeArticleRepository extends JpaRepository<KnowledgeArticle, Long> {
    List<KnowledgeArticle> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(String title, String category);
}
