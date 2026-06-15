package com.tracker.job_tracker.DTO;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import com.tracker.job_tracker.Model.JobApplication;

@Data
public class UpdateStatusRequest {

    @NotNull(message = "Status is required")
    private JobApplication.Status status;
}