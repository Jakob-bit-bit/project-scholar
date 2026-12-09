
package com.forgotten_sprint.project_scholar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class EnrollmentStatusUpdateRequest {

    @NotBlank
    @Pattern(regexp = "ACTIVE|CANCELLED")
    private String status;

    public EnrollmentStatusUpdateRequest() {
    }

    public EnrollmentStatusUpdateRequest(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
