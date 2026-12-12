package com.forgottensprint.project_scholar_enrollment_service.exception;

public class EnrollmentNotFoundException extends RuntimeException {

    public EnrollmentNotFoundException(Long id) {
        super("Enrollment not found with ID: " + id);
    }
}