package com.forgottensprint.project_scholar_enrollment_service.exception;

public class DuplicateEnrollmentException extends RuntimeException {

    public DuplicateEnrollmentException() {
        super("You are already enrolled in this course.");
    }
}