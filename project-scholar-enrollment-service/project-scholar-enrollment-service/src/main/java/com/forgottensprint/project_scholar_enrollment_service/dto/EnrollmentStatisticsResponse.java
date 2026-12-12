package com.forgottensprint.project_scholar_enrollment_service.dto;

public class EnrollmentStatisticsResponse {

    private Long courseId;
    private Long totalEnrollments;

    public EnrollmentStatisticsResponse(Long courseId, Long totalEnrollments) {
        this.courseId = courseId;
        this.totalEnrollments = totalEnrollments;
    }

    public Long getCourseId() {
        return courseId;
    }

    public Long getTotalEnrollments() {
        return totalEnrollments;
    }
}