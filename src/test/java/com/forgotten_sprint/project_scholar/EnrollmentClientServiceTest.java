
package com.forgotten_sprint.project_scholar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;

import com.forgotten_sprint.project_scholar.dto.EnrollmentResponse;
import com.forgotten_sprint.project_scholar.service.EnrollmentClientService;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;


import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.forgotten_sprint.project_scholar.dto.EnrollmentStatisticsResponse;
import com.forgotten_sprint.project_scholar.dto.EnrollmentStatusUpdateRequest;
import com.forgotten_sprint.project_scholar.dto.EnrollmentRequest;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.mockito.ArgumentCaptor;
import java.util.List;
import org.springframework.web.client.ResourceAccessException;

class EnrollmentClientServiceTest {

    @Test
    void getEnrollmentByIdReturnsEnrollment() {

        RestTemplate restTemplate = mock(RestTemplate.class);

        EnrollmentClientService service =
                new EnrollmentClientService(
                        restTemplate,
                        "http://localhost:8081"
                );

        EnrollmentResponse expected = new EnrollmentResponse();
        expected.setEnrollmentId(10L);
        expected.setCourseId(1L);
        expected.setUsername("teststudent");
        expected.setStatus("ACTIVE");

        when(restTemplate.getForObject(
                "http://localhost:8081/api/enrollments/{id}",
                EnrollmentResponse.class,
                10L
        )).thenReturn(expected);

        EnrollmentResponse actual =
                service.getEnrollmentById(10L);

        assertNotNull(actual);
        assertEquals(10L, actual.getEnrollmentId());
        assertEquals(1L, actual.getCourseId());
        assertEquals("teststudent", actual.getUsername());
        assertEquals("ACTIVE", actual.getStatus());
    }
    

	@Test
	void getStudentEnrollmentsReturnsActiveEnrollments() {
	
	    RestTemplate restTemplate = mock(RestTemplate.class);
	
	    EnrollmentClientService service =
	            new EnrollmentClientService(
	                    restTemplate,
	                    "http://localhost:8081"
	            );
	
	    EnrollmentResponse first = new EnrollmentResponse();
	    first.setEnrollmentId(1L);
	    first.setCourseId(2L);
	    first.setUsername("teststudent");
	    first.setStatus("ACTIVE");
	
	    EnrollmentResponse second = new EnrollmentResponse();
	    second.setEnrollmentId(3L);
	    second.setCourseId(5L);
	    second.setUsername("teststudent");
	    second.setStatus("ACTIVE");
	
	    EnrollmentResponse[] expected = {first, second};
	
	    when(restTemplate.getForObject(
	            "http://localhost:8081/api/enrollments/student/{username}",
	            EnrollmentResponse[].class,
	            "teststudent"
	    )).thenReturn(expected);
	
	    List<EnrollmentResponse> actual =
	            service.getStudentEnrollments("teststudent");
	
	    assertNotNull(actual);
	    assertEquals(2, actual.size());
	    assertEquals(2L, actual.get(0).getCourseId());
	    assertEquals(5L, actual.get(1).getCourseId());
	    assertTrue(actual.stream()
	            .allMatch(e -> "ACTIVE".equals(e.getStatus())));
	}

	@Test
	void createEnrollmentReturnsCreatedEnrollment() {
	
	    RestTemplate restTemplate = mock(RestTemplate.class);
	
	    EnrollmentClientService service =
	            new EnrollmentClientService(
	                    restTemplate,
	                    "http://localhost:8081"
	            );
	
	    EnrollmentResponse expected = new EnrollmentResponse();
	    expected.setEnrollmentId(10L);
	    expected.setCourseId(1L);
	    expected.setUsername("teststudent");
	    expected.setStatus("ACTIVE");
	
	    when(restTemplate.exchange(
	            eq("http://localhost:8081/api/enrollments"),
	            eq(HttpMethod.POST),
	            any(HttpEntity.class),
	            eq(EnrollmentResponse.class)
	    )).thenReturn(
	            new ResponseEntity<>(expected, HttpStatus.CREATED)
	    );
	
	    EnrollmentResponse actual =
	            service.createEnrollment(1L, "teststudent");
	
	    assertNotNull(actual);
	    assertEquals(10L, actual.getEnrollmentId());
	    assertEquals(1L, actual.getCourseId());
	    assertEquals("teststudent", actual.getUsername());
	    assertEquals("ACTIVE", actual.getStatus());
	

		ArgumentCaptor<HttpEntity> entityCaptor =
		        ArgumentCaptor.forClass(HttpEntity.class);
		
		verify(restTemplate).exchange(
		        eq("http://localhost:8081/api/enrollments"),
		        eq(HttpMethod.POST),
		        entityCaptor.capture(),
		        eq(EnrollmentResponse.class)
		);
		
		EnrollmentRequest sentRequest = assertInstanceOf(
		        EnrollmentRequest.class,
		        entityCaptor.getValue().getBody()
		);
		
		assertEquals(1L, sentRequest.getCourseId());
		assertEquals("teststudent", sentRequest.getUsername());

	}

	@Test
	void cancelEnrollmentUpdatesStatusToCancelled() {
	
	    RestTemplate restTemplate = mock(RestTemplate.class);
	
	    EnrollmentClientService service =
	            new EnrollmentClientService(
	                    restTemplate,
	                    "http://localhost:8081"
	            );
	
	    EnrollmentResponse expected = new EnrollmentResponse();
	    expected.setEnrollmentId(10L);
	    expected.setCourseId(1L);
	    expected.setUsername("teststudent");
	    expected.setStatus("CANCELLED");
	
	    when(restTemplate.exchange(
	            eq("http://localhost:8081/api/enrollments/{id}"),
	            eq(HttpMethod.PUT),
	            any(HttpEntity.class),
	            eq(EnrollmentResponse.class),
	            eq(10L)
	    )).thenReturn(
	            new ResponseEntity<>(expected, HttpStatus.OK)
	    );
	
	    EnrollmentResponse actual = service.cancelEnrollment(10L);
	
	    assertNotNull(actual);
	    assertEquals(10L, actual.getEnrollmentId());
	    assertEquals("CANCELLED", actual.getStatus());
	

		ArgumentCaptor<HttpEntity> entityCaptor =
		        ArgumentCaptor.forClass(HttpEntity.class);
		
		verify(restTemplate).exchange(
		        eq("http://localhost:8081/api/enrollments/{id}"),
		        eq(HttpMethod.PUT),
		        entityCaptor.capture(),
		        eq(EnrollmentResponse.class),
		        eq(10L)
		);
		
		EnrollmentStatusUpdateRequest sentRequest = assertInstanceOf(
		        EnrollmentStatusUpdateRequest.class,
		        entityCaptor.getValue().getBody()
		);
		
		assertEquals("CANCELLED", sentRequest.getStatus());

	}
	

	@Test
	void getEnrollmentStatisticsReturnsCourseCounts() {
	
	    RestTemplate restTemplate = mock(RestTemplate.class);
	
	    EnrollmentClientService service =
	            new EnrollmentClientService(
	                    restTemplate,
	                    "http://localhost:8081"
	            );
	
	    EnrollmentStatisticsResponse first =
	            new EnrollmentStatisticsResponse();
	    first.setCourseId(1L);
	    first.setTotalEnrollments(12L);
	
	    EnrollmentStatisticsResponse second =
	            new EnrollmentStatisticsResponse();
	    second.setCourseId(2L);
	    second.setTotalEnrollments(7L);
	
	    EnrollmentStatisticsResponse[] expected = {first, second};
	
	    when(restTemplate.getForObject(
	            "http://localhost:8081/api/enrollments/statistics",
	            EnrollmentStatisticsResponse[].class
	    )).thenReturn(expected);
	
	    List<EnrollmentStatisticsResponse> actual =
	            service.getEnrollmentStatistics();
	
	    assertNotNull(actual);
	    assertEquals(2, actual.size());
	
	    assertEquals(1L, actual.get(0).getCourseId());
	    assertEquals(12L, actual.get(0).getTotalEnrollments());
	
	    assertEquals(2L, actual.get(1).getCourseId());
	    assertEquals(7L, actual.get(1).getTotalEnrollments());
	}

	@Test
	void getStudentEnrollmentsThrowsExceptionWhenResponseIsNull() {
	
	    RestTemplate restTemplate = mock(RestTemplate.class);
	
	    EnrollmentClientService service =
	            new EnrollmentClientService(
	                    restTemplate,
	                    "http://localhost:8081"
	            );
	
	    when(restTemplate.getForObject(
	            "http://localhost:8081/api/enrollments/student/{username}",
	            EnrollmentResponse[].class,
	            "teststudent"
	    )).thenReturn(null);
	
	    IllegalStateException exception = assertThrows(
	            IllegalStateException.class,
	            () -> service.getStudentEnrollments("teststudent")
	    );
	
	    assertEquals(
	            "Enrollment service returned no response body.",
	            exception.getMessage()
	    );
	}

	@Test
	void getStudentEnrollmentsPropagatesConnectionError() {
	
	    RestTemplate restTemplate = mock(RestTemplate.class);
	
	    EnrollmentClientService service =
	            new EnrollmentClientService(
	                    restTemplate,
	                    "http://localhost:8081"
	            );
	
	    when(restTemplate.getForObject(
	            "http://localhost:8081/api/enrollments/student/{username}",
	            EnrollmentResponse[].class,
	            "teststudent"
	    )).thenThrow(
	            new ResourceAccessException(
	                    "Connection refused"
	            )
	    );
	
	    ResourceAccessException exception = assertThrows(
	            ResourceAccessException.class,
	            () -> service.getStudentEnrollments("teststudent")
	    );
	
	    assertEquals("Connection refused", exception.getMessage());
	}

}
