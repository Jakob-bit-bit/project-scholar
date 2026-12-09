package com.forgotten_sprint.project_scholar.service;

import com.forgotten_sprint.project_scholar.dto.EnrollmentResponse;
import com.forgotten_sprint.project_scholar.model.Course;
import com.forgotten_sprint.project_scholar.model.CourseStatus;
import com.forgotten_sprint.project_scholar.repository.CourseRepository;
import java.util.List;
import java.util.ArrayList;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.forgotten_sprint.project_scholar.dto.MyCourseView;

@Service
public class EnrollmentService {
	private final CourseRepository courseRepository;
	private final EnrollmentClientService enrollmentClientService;
	
	
	 public EnrollmentService(
	            CourseRepository courseRepository,
	            EnrollmentClientService enrollmentClientService) {

	        this.courseRepository = courseRepository;
	        this.enrollmentClientService = enrollmentClientService;
	    }

	    public EnrollmentResponse enrollInCourse(
	            Long courseId, String username) {

	        Course course = courseRepository.findById(courseId)
	                .orElseThrow(() -> new IllegalArgumentException(
	                        "Course not found."
	                ));

	        if (course.getStatus() != CourseStatus.ACTIVE) {
	            throw new IllegalStateException(
	                    "Enrollment is not available for this course."
	            );
	        }

	        return enrollmentClientService.createEnrollment(
	                courseId, username
	        );
	    }

	public List<MyCourseView> getMyCourses(String username) {
	
	    List<EnrollmentResponse> enrollments =
	            enrollmentClientService.getStudentEnrollments(username);
	
	    List<MyCourseView> myCourses = new ArrayList<>();
	
	    for (EnrollmentResponse enrollment : enrollments) {
	
	        Course course = courseRepository
	                .findById(enrollment.getCourseId())
	                .orElse(null);
	
	        if (course == null) {
	
	            myCourses.add(new MyCourseView(
	                    enrollment.getEnrollmentId(),
	                    enrollment.getCourseId(),
	                    null,
	                    "Course information unavailable",
	                    null,
	                    enrollment.getEnrolledAt(),
	                    false
	            ));
	
	        } else {
	
	            myCourses.add(new MyCourseView(
	                    enrollment.getEnrollmentId(),
	                    enrollment.getCourseId(),
	                    course.getCourseCode(),
	                    course.getTitle(),
	                    course.getCategory(),
	                    enrollment.getEnrolledAt(),
	                    true
	            ));
	        }
	    }
	
	    return myCourses;
	}

	public EnrollmentResponse cancelMyEnrollment(
	        Long enrollmentId, String username) {
	
	    EnrollmentResponse enrollment =
	            enrollmentClientService.getEnrollmentById(enrollmentId);
	
	    if (enrollment == null) {
	        throw new IllegalStateException(
	                "Enrollment service returned no response body."
	        );
	    }
	
	    if (!username.equals(enrollment.getUsername())) {
	        throw new AccessDeniedException(
	                "You cannot cancel another student's enrollment."
	        );
	    }
	
	    if (!"ACTIVE".equals(enrollment.getStatus())) {
	        throw new IllegalStateException(
	                "Only active enrollments can be cancelled."
	        );
	    }
	
	    return enrollmentClientService.cancelEnrollment(enrollmentId);
	}

}
