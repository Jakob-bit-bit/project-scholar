package com.forgotten_sprint.project_scholar.dto;

public class EnrollmentStatisticsResponse {
	private Long courseId;
	private Long totalEnrollments;
	
	public EnrollmentStatisticsResponse() {
		
	}
	public Long getCourseId() {
		return courseId;
	}
	public void setCourseId(Long courseId) {
		this.courseId = courseId;
	}
	public Long getTotalEnrollments() {
		return totalEnrollments;
	}
	public void setTotalEnrollments(Long totalEnrollments) {
		this.totalEnrollments = totalEnrollments;
	}
	
}
