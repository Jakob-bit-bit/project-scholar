package com.forgottensprint.project_scholar_enrollment_service.dto;

public class EnrollmentErrorResponse {

    private String code;
    private String message;

    public EnrollmentErrorResponse(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}