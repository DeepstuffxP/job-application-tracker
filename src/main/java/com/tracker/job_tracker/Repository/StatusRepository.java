package com.tracker.job_tracker.Repository;

import com.tracker.job_tracker.Model.JobApplication;
import com.tracker.job_tracker.Model.StatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StatusRepository extends JpaRepository<StatusHistory, Long> {
    List<StatusHistory> findByApplicationOrderByChangedAtDesc(JobApplication application);
}