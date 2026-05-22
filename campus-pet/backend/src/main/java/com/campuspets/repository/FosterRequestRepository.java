package com.campuspets.repository;

import com.campuspets.domain.FosterRequest;
import com.campuspets.domain.ReviewStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FosterRequestRepository extends JpaRepository<FosterRequest, Long> {
    List<FosterRequest> findByStatus(ReviewStatus status);
}
