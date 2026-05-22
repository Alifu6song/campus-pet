package com.campuspets.api;

import com.campuspets.domain.*;
import com.campuspets.repository.*;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/foster")
public class FosterController {
    private final FosterRequestRepository fosterRequestRepository;
    private final FosterApplicationRepository fosterApplicationRepository;
    private final PetRepository petRepository;
    private final UserRepository userRepository;

    public FosterController(FosterRequestRepository fosterRequestRepository,
                            FosterApplicationRepository fosterApplicationRepository,
                            PetRepository petRepository,
                            UserRepository userRepository) {
        this.fosterRequestRepository = fosterRequestRepository;
        this.fosterApplicationRepository = fosterApplicationRepository;
        this.petRepository = petRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/requests")
    public ApiResponse<List<FosterRequest>> requests(@RequestParam(required = false) ReviewStatus status) {
        if (status == null) {
            return ApiResponse.ok(fosterRequestRepository.findAll());
        }
        return ApiResponse.ok(fosterRequestRepository.findByStatus(status));
    }

    @PostMapping("/requests")
    public ApiResponse<FosterRequest> createRequest(@RequestBody FosterRequestDto dto) {
        if (dto.endDate().isBefore(dto.startDate()) || dto.endDate().isEqual(dto.startDate())) {
            return ApiResponse.fail("寄养结束时间必须晚于开始时间");
        }
        Pet pet = petRepository.findById(dto.petId()).orElseThrow();
        User requester = userRepository.findById(dto.requesterId()).orElseThrow();
        FosterRequest request = new FosterRequest();
        request.setPet(pet);
        request.setRequester(requester);
        request.setStartDate(dto.startDate());
        request.setEndDate(dto.endDate());
        request.setLocation(dto.location());
        request.setRequirements(dto.requirements());
        request.setStatus(ReviewStatus.PENDING);
        return ApiResponse.ok(fosterRequestRepository.save(request));
    }

    @PostMapping("/requests/{id}/applications")
    public ApiResponse<FosterApplication> apply(@PathVariable Long id, @RequestBody FosterApplicationDto dto) {
        FosterRequest request = fosterRequestRepository.findById(id).orElseThrow();
        User applicant = userRepository.findById(dto.applicantId()).orElseThrow();
        FosterApplication application = new FosterApplication();
        application.setFosterRequest(request);
        application.setApplicant(applicant);
        application.setMessage(dto.message());
        return ApiResponse.ok(fosterApplicationRepository.save(application));
    }

    @GetMapping("/requests/{id}/applications")
    public ApiResponse<List<FosterApplication>> applications(@PathVariable Long id) {
        return ApiResponse.ok(fosterApplicationRepository.findByFosterRequestId(id));
    }

    public record FosterRequestDto(Long petId, Long requesterId, LocalDate startDate, LocalDate endDate,
                                   String location, String requirements) {
    }

    public record FosterApplicationDto(Long applicantId, String message) {
    }
}
