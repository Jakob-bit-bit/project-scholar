
package com.forgotten_sprint.project_scholar.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.forgotten_sprint.project_scholar.dto.EnrollmentStatusUpdateRequest;
import com.forgotten_sprint.project_scholar.dto.EnrollmentResponse;
import java.util.Arrays;
import java.util.List;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import com.forgotten_sprint.project_scholar.dto.EnrollmentStatisticsResponse;
import com.forgotten_sprint.project_scholar.dto.EnrollmentRequest;


@Service
public class EnrollmentClientService {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public EnrollmentClientService(
            RestTemplate restTemplate,
            @Value("${enrollment.service.base-url}") String baseUrl) {

        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public EnrollmentResponse getEnrollmentById(Long enrollmentId) {

        String url = baseUrl + "/api/enrollments/{id}";

        return restTemplate.getForObject(
                url,
                EnrollmentResponse.class,
                enrollmentId
        );
    }
    

	public List<EnrollmentResponse> getStudentEnrollments(String username) {
	
	    String url = baseUrl + "/api/enrollments/student/{username}";
	
	    EnrollmentResponse[] enrollments = restTemplate.getForObject(
	            url,
	            EnrollmentResponse[].class,
	            username
	    );
	
	    if (enrollments == null) {
	        throw new IllegalStateException(
	                "Enrollment service returned no response body."
	        );
	    }
	
	    return Arrays.asList(enrollments);
	}
	
	
	public EnrollmentResponse createEnrollment(
	        Long courseId, String username) {
	
	    String url = baseUrl + "/api/enrollments";
	
	    EnrollmentRequest request =
	            new EnrollmentRequest(courseId, username);
	
	    HttpEntity<EnrollmentRequest> entity =
	            new HttpEntity<>(request);
	
	    ResponseEntity<EnrollmentResponse> response =
	            restTemplate.exchange(
	                    url,
	                    HttpMethod.POST,
	                    entity,
	                    EnrollmentResponse.class
	            );
	
	    if (response.getBody() == null) {
	        throw new IllegalStateException(
	                "Enrollment service returned no response body."
	        );
	    }
	
	    return response.getBody();
	}

	public EnrollmentResponse cancelEnrollment(Long enrollmentId) {
	
	    String url = baseUrl + "/api/enrollments/{id}";
	
	    EnrollmentStatusUpdateRequest request =
	            new EnrollmentStatusUpdateRequest("CANCELLED");
	
	    HttpEntity<EnrollmentStatusUpdateRequest> entity =
	            new HttpEntity<>(request);
	
	    ResponseEntity<EnrollmentResponse> response =
	            restTemplate.exchange(
	                    url,
	                    HttpMethod.PUT,
	                    entity,
	                    EnrollmentResponse.class,
	                    enrollmentId
	            );
	
	    if (response.getBody() == null) {
	        throw new IllegalStateException(
	                "Enrollment service returned no response body."
	        );
	    }
	
	    return response.getBody();
	}

	public List<EnrollmentStatisticsResponse> getEnrollmentStatistics() {
	
	    String url = baseUrl + "/api/enrollments/statistics";
	
	    EnrollmentStatisticsResponse[] statistics =
	            restTemplate.getForObject(
	                    url,
	                    EnrollmentStatisticsResponse[].class
	            );
	
	    if (statistics == null) {
	        throw new IllegalStateException(
	                "Enrollment service returned no statistics response body."
	        );
	    }
	
	    return Arrays.asList(statistics);
	}

}
