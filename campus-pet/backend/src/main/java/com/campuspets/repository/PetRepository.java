package com.campuspets.repository;

import com.campuspets.domain.Pet;
import com.campuspets.domain.ReviewStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PetRepository extends JpaRepository<Pet, Long> {
    List<Pet> findByReviewStatus(ReviewStatus reviewStatus);
    List<Pet> findByOwnerId(Long ownerId);
}
