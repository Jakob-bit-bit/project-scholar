
package com.forgotten_sprint.project_scholar.dto;

import java.time.LocalDateTime;

public class MyCourseView {

    private Long enrollmentId;
    private Long courseId;
    private String courseCode;
    private String title;
    private String category;
    private LocalDateTime enrolledAt;
    private boolean courseAvailable;

    public MyCourseView(
            Long enrollmentId,
            Long courseId,
            String courseCode,
            String title,
            String category,
            LocalDateTime enrolledAt,
            boolean courseAvailable) {

        this.enrollmentId = enrollmentId;
        this.courseId = courseId;
        this.courseCode = courseCode;
        this.title = title;
        this.category = category;
        this.enrolledAt = enrolledAt;
        this.courseAvailable = courseAvailable;
    }

    public Long getEnrollmentId() {
        return enrollmentId;
    }

    public Long getCourseId() {
        return courseId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public LocalDateTime getEnrolledAt() {
        return enrolledAt;
    }

    public boolean isCourseAvailable() {
        return courseAvailable;
    }
}
