package com.campuspets.repository;

import com.campuspets.domain.AdoptionPost;
import com.campuspets.domain.ReviewStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdoptionPostRepository extends JpaRepository<AdoptionPost, Long> {
    List<AdoptionPost> findByStatus(ReviewStatus status);
}
