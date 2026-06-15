package com.tracker.job_tracker.Controller;

import com.tracker.job_tracker.Model.JobApplication;
import com.tracker.job_tracker.Model.StatusHistory;
import com.tracker.job_tracker.DTO.JobApplicationRequest;
import com.tracker.job_tracker.DTO.UpdateStatusRequest;
import com.tracker.job_tracker.Service.JobApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class JobApplicationController {

    private final JobApplicationService jobApplicationService;

    @PostMapping
    public ResponseEntity<JobApplication> create(Authentication authentication,
                                                 @Valid @RequestBody JobApplicationRequest request) {
        return ResponseEntity.ok(jobApplicationService.create(authentication.getName(), request));
    }

    @GetMapping
    public ResponseEntity<Page<JobApplication>> getMyApplications(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(jobApplicationService.getMyApplications(authentication.getName(), pageable));
    }

    @GetMapping("/filter")
    public ResponseEntity<Page<JobApplication>> getByStatus(
            Authentication authentication,
            @RequestParam JobApplication.Status status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(jobApplicationService.getByStatus(authentication.getName(), status, pageable));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<JobApplication> updateStatus(@PathVariable Long id,
                                                       Authentication authentication,
                                                       @Valid @RequestBody UpdateStatusRequest request) {
        return ResponseEntity.ok(jobApplicationService.updateStatus(id, authentication.getName(), request.getStatus()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        jobApplicationService.delete(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<StatusHistory>> getHistory(@PathVariable Long id) {
        return ResponseEntity.ok(jobApplicationService.getHistory(id));
    }
}