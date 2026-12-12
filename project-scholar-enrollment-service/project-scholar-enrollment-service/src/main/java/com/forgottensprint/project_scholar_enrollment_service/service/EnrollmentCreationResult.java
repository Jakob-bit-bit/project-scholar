package com.forgottensprint.project_scholar_enrollment_service.service;

import com.forgottensprint.project_scholar_enrollment_service.model.Enrollment;

public class EnrollmentCreationResult {

    private final Enrollment enrollment;
    private final boolean created;

    public EnrollmentCreationResult(Enrollment enrollment, boolean created) {
        this.enrollment = enrollment;
        this.created = created;
    }

    public Enrollment getEnrollment() {
        return enrollment;
    }

    public boolean isCreated() {
        return created;
    }
}