package com.campuspets.api;

import com.campuspets.domain.Pet;
import com.campuspets.domain.ReviewStatus;
import com.campuspets.domain.User;
import com.campuspets.domain.VaccineStatus;
import com.campuspets.repository.PetRepository;
import com.campuspets.repository.UserRepository;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pets")
public class PetController {
    private final PetRepository petRepository;
    private final UserRepository userRepository;

    public PetController(PetRepository petRepository, UserRepository userRepository) {
        this.petRepository = petRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ApiResponse<List<Pet>> list(@RequestParam(required = false) Long ownerId) {
        if (ownerId != null) {
            return ApiResponse.ok(petRepository.findByOwnerId(ownerId));
        }
        return ApiResponse.ok(petRepository.findAll());
    }

    @PostMapping
    public ApiResponse<Pet> create(@RequestBody PetRequest request) {
        User owner = userRepository.findById(request.ownerId()).orElseThrow();
        Pet pet = new Pet();
        pet.setOwner(owner);
        pet.setName(request.name());
        pet.setType(request.type());
        pet.setBreed(request.breed());
        pet.setAge(request.age());
        pet.setPhotoUrl(request.photoUrl());
        pet.setDescription(request.description());
        pet.setVaccineStatus(request.vaccineStatus() == null ? VaccineStatus.UNKNOWN : request.vaccineStatus());
        pet.setReviewStatus(ReviewStatus.PENDING);
        return ApiResponse.ok(petRepository.save(pet));
    }

    public record PetRequest(Long ownerId, String name, String type, String breed, Integer age, String photoUrl,
                             String description, VaccineStatus vaccineStatus) {
    }
}
