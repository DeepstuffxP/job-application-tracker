package com.tracker.job_tracker.Repository;

import com.tracker.job_tracker.Model.JobApplication;
import com.tracker.job_tracker.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    Page<JobApplication> findByUser(User user, Pageable pageable);
    Page<JobApplication> findByUserAndStatus(User user, JobApplication.Status status, Pageable pageable);
    List<JobApplication> findByStatus(JobApplication.Status status);
}