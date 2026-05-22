package com.campuspets.api;

import com.campuspets.domain.KnowledgeArticle;
import com.campuspets.repository.KnowledgeArticleRepository;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {
    private final KnowledgeArticleRepository repository;

    public ArticleController(KnowledgeArticleRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public ApiResponse<List<KnowledgeArticle>> list(@RequestParam(required = false) String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return ApiResponse.ok(repository.findAll());
        }
        return ApiResponse.ok(repository.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(keyword, keyword));
    }

    @GetMapping("/{id}")
    public ApiResponse<KnowledgeArticle> detail(@PathVariable Long id) {
        return ApiResponse.ok(repository.findById(id).orElseThrow());
    }
}
