package com.forgottensprint.project_scholar_enrollment_service.dto;

import com.forgottensprint.project_scholar_enrollment_service.model.Enrollment;
import com.forgottensprint.project_scholar_enrollment_service.model.EnrollmentStatus;

import java.time.LocalDateTime;

public class EnrollmentResponse {

    private Long enrollmentId;
    private Long courseId;
    private String username;
    private EnrollmentStatus status;
    private LocalDateTime enrolledAt;

    public EnrollmentResponse(Enrollment enrollment) {
        this.enrollmentId = enrollment.getEnrollmentId();
        this.courseId = enrollment.getCourseId();
        this.username = enrollment.getUsername();
        this.status = enrollment.getStatus();
        this.enrolledAt = enrollment.getEnrolledAt();
    }

    public Long getEnrollmentId() {
        return enrollmentId;
    }

    public Long getCourseId() {
        return courseId;
    }

    public String getUsername() {
        return username;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public LocalDateTime getEnrolledAt() {
        return enrolledAt;
    }
}