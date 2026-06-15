package com.tracker.job_tracker.Service;

import com.tracker.job_tracker.Model.JobApplication;
import com.tracker.job_tracker.Model.StatusHistory;
import com.tracker.job_tracker.Model.User;
import com.tracker.job_tracker.DTO.JobApplicationRequest;
import com.tracker.job_tracker.Repository.JobApplicationRepository;
import com.tracker.job_tracker.Repository.StatusRepository;
import com.tracker.job_tracker.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JobApplicationService {

    private final JobApplicationRepository jobApplicationRepository;
    private final StatusRepository statusHistoryRepository;
    private final UserRepository userRepository;

    public JobApplication create(String email, JobApplicationRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found!"));

        JobApplication app = new JobApplication();
        app.setCompany(request.getCompany());
        app.setPosition(request.getPosition());
        app.setNotes(request.getNotes());
        app.setUser(user);
        if (request.getAppliedDate() != null) {
            app.setAppliedDate(request.getAppliedDate());
        }

        return jobApplicationRepository.save(app);
    }

    public Page<JobApplication> getMyApplications(String email, Pageable pageable) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found!"));
        return jobApplicationRepository.findByUser(user, pageable);
    }

    public Page<JobApplication> getByStatus(String email, JobApplication.Status status, Pageable pageable) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found!"));
        return jobApplicationRepository.findByUserAndStatus(user, status, pageable);
    }

    public JobApplication updateStatus(Long id, String email, JobApplication.Status newStatus) {
        JobApplication app = jobApplicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found!"));

        if (!app.getUser().getEmail().equals(email)) {
            throw new RuntimeException("Not your application!");
        }

        // save status history
        StatusHistory history = new StatusHistory();
        history.setApplication(app);
        history.setOldStatus(app.getStatus());
        history.setNewStatus(newStatus);
        statusHistoryRepository.save(history);

        app.setStatus(newStatus);
        return jobApplicationRepository.save(app);
    }

    public void delete(Long id, String email) {
        JobApplication app = jobApplicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found!"));
        if (!app.getUser().getEmail().equals(email)) {
            throw new RuntimeException("Not your application!");
        }
        jobApplicationRepository.delete(app);
    }

    public List<StatusHistory> getHistory(Long id) {
        JobApplication app = jobApplicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found!"));
        return statusHistoryRepository.findByApplicationOrderByChangedAtDesc(app);
    }

    // runs every day at midnight
    @Scheduled(cron = "0 0 0 * * *")
    public void markExpiredApplications() {
        List<JobApplication> applied = jobApplicationRepository.findByStatus(JobApplication.Status.APPLIED);
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);

        for (JobApplication app : applied) {
            if (app.getAppliedDate() != null && app.getAppliedDate().isBefore(thirtyDaysAgo)) {
                StatusHistory history = new StatusHistory();
                history.setApplication(app);
                history.setOldStatus(app.getStatus());
                history.setNewStatus(JobApplication.Status.EXPIRED);
                statusHistoryRepository.save(history);

                app.setStatus(JobApplication.Status.EXPIRED);
                jobApplicationRepository.save(app);
            }
        }
    }
}