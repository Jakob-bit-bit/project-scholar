package com.forgotten_sprint.project_scholar.dto;

public class EnrollmentErrorResponse {
	private String code;
	private String message;
	public EnrollmentErrorResponse(){
		
	}
	public EnrollmentErrorResponse(String code, String message){
		this.code = code;
		this.message = message;
	}
	public String getCode() {
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
	
}
