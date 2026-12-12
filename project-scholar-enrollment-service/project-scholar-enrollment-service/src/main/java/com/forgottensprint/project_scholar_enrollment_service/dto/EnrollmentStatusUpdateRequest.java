package com.forgottensprint.project_scholar_enrollment_service.dto;

import com.forgottensprint.project_scholar_enrollment_service.model.EnrollmentStatus;

import jakarta.validation.constraints.NotNull;

public class EnrollmentStatusUpdateRequest {

    @NotNull
    private EnrollmentStatus status;

    public EnrollmentStatus getStatus() {
        return status;
    }

    public void setStatus(EnrollmentStatus status) {
        this.status = status;
    }
}