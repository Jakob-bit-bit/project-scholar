package com.forgotten_sprint.project_scholar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class EnrollmentRequest {
	@NotNull
	@Positive
	private Long courseId;
	
	@NotBlank
	@Size(max = 50)
	private String username;
	public EnrollmentRequest() {
		
	}
	public EnrollmentRequest(Long courseId, String username) {
		this.courseId = courseId;
		this.username = username;
		
		}
	public Long getCourseId() {
		return courseId;
	}
	public void setCourseId(Long courseId) {
		this.courseId = courseId;
		
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
}
