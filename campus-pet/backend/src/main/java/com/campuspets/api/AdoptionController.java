package com.campuspets.api;

import com.campuspets.domain.AdoptionPost;
import com.campuspets.domain.ReviewStatus;
import com.campuspets.domain.User;
import com.campuspets.repository.AdoptionPostRepository;
import com.campuspets.repository.UserRepository;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/adoption")
public class AdoptionController {
    private final AdoptionPostRepository adoptionPostRepository;
    private final UserRepository userRepository;

    public AdoptionController(AdoptionPostRepository adoptionPostRepository, UserRepository userRepository) {
        this.adoptionPostRepository = adoptionPostRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ApiResponse<List<AdoptionPost>> list(@RequestParam(required = false) ReviewStatus status) {
        if (status == null) {
            return ApiResponse.ok(adoptionPostRepository.findAll());
        }
        return ApiResponse.ok(adoptionPostRepository.findByStatus(status));
    }

    @PostMapping
    public ApiResponse<AdoptionPost> create(@RequestBody AdoptionPostDto dto) {
        User publisher = userRepository.findById(dto.publisherId()).orElseThrow();
        AdoptionPost post = new AdoptionPost();
        post.setPublisher(publisher);
        post.setTitle(dto.title());
        post.setAnimalType(dto.animalType());
        post.setLocation(dto.location());
        post.setContact(dto.contact());
        post.setPhotoUrl(dto.photoUrl());
        post.setDescription(dto.description());
        post.setStatus(ReviewStatus.PENDING);
        return ApiResponse.ok(adoptionPostRepository.save(post));
    }

    public record AdoptionPostDto(Long publisherId, String title, String animalType, String location, String contact,
                                  String photoUrl, String description) {
    }
}
