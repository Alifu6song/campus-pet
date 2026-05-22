package com.campuspets.repository;

import com.campuspets.domain.FosterApplication;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FosterApplicationRepository extends JpaRepository<FosterApplication, Long> {
    List<FosterApplication> findByFosterRequestId(Long fosterRequestId);
}
