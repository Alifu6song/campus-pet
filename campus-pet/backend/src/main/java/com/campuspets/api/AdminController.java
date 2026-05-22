package com.campuspets.api;

import com.campuspets.domain.*;
import com.campuspets.repository.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UserRepository userRepository;
    private final PetRepository petRepository;
    private final FosterRequestRepository fosterRequestRepository;
    private final AdoptionPostRepository adoptionPostRepository;
    private final KnowledgeArticleRepository articleRepository;
    private final AuditLogRepository auditLogRepository;

    public AdminController(UserRepository userRepository,
                           PetRepository petRepository,
                           FosterRequestRepository fosterRequestRepository,
                           AdoptionPostRepository adoptionPostRepository,
                           KnowledgeArticleRepository articleRepository,
                           AuditLogRepository auditLogRepository) {
        this.userRepository = userRepository;
        this.petRepository = petRepository;
        this.fosterRequestRepository = fosterRequestRepository;
        this.adoptionPostRepository = adoptionPostRepository;
        this.articleRepository = articleRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("users", userRepository.count());
        data.put("pets", petRepository.count());
        data.put("pendingPets", petRepository.findByReviewStatus(ReviewStatus.PENDING).size());
        data.put("fosterRequests", fosterRequestRepository.count());
        data.put("adoptionPosts", adoptionPostRepository.count());
        data.put("articles", articleRepository.count());
        return ApiResponse.ok(data);
    }

    @GetMapping("/users")
    public ApiResponse<List<User>> users() {
        return ApiResponse.ok(userRepository.findAll());
    }

    @GetMapping("/pets/pending")
    public ApiResponse<List<Pet>> pendingPets() {
        return ApiResponse.ok(petRepository.findByReviewStatus(ReviewStatus.PENDING));
    }

    @PatchMapping("/pets/{id}/status")
    public ApiResponse<Pet> updatePetStatus(@PathVariable Long id, @RequestBody StatusDto dto) {
        Pet pet = petRepository.findById(id).orElseThrow();
        pet.setReviewStatus(dto.status());
        Pet saved = petRepository.save(pet);
        auditLogRepository.save(new AuditLog(dto.actor(), "PET_" + dto.status(), "pet", id));
        return ApiResponse.ok(saved);
    }

    @PatchMapping("/foster/{id}/status")
    public ApiResponse<FosterRequest> updateFosterStatus(@PathVariable Long id, @RequestBody StatusDto dto) {
        FosterRequest request = fosterRequestRepository.findById(id).orElseThrow();
        request.setStatus(dto.status());
        FosterRequest saved = fosterRequestRepository.save(request);
        auditLogRepository.save(new AuditLog(dto.actor(), "FOSTER_" + dto.status(), "foster_request", id));
        return ApiResponse.ok(saved);
    }

    @PatchMapping("/adoption/{id}/status")
    public ApiResponse<AdoptionPost> updateAdoptionStatus(@PathVariable Long id, @RequestBody StatusDto dto) {
        AdoptionPost post = adoptionPostRepository.findById(id).orElseThrow();
        post.setStatus(dto.status());
        AdoptionPost saved = adoptionPostRepository.save(post);
        auditLogRepository.save(new AuditLog(dto.actor(), "ADOPTION_" + dto.status(), "adoption_post", id));
        return ApiResponse.ok(saved);
    }

    @PostMapping("/articles")
    public ApiResponse<KnowledgeArticle> createArticle(@RequestBody KnowledgeArticle article) {
        return ApiResponse.ok(articleRepository.save(article));
    }

    @GetMapping("/audit-logs")
    public ApiResponse<List<AuditLog>> auditLogs() {
        return ApiResponse.ok(auditLogRepository.findAll());
    }

    public record StatusDto(ReviewStatus status, String actor) {
    }
}
