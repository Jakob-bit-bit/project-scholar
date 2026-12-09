
package com.forgotten_sprint.project_scholar.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.forgotten_sprint.project_scholar.dto.MyCourseView;
import com.forgotten_sprint.project_scholar.service.EnrollmentService;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.util.List;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.access.AccessDeniedException;

@Controller
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }


	@PostMapping("/courses/{courseId}/enroll")
	public String enroll(
	        @PathVariable Long courseId,
	        Authentication authentication,
	        RedirectAttributes redirectAttributes) {
	
	    String username = authentication.getName();
	
	    try {
	        enrollmentService.enrollInCourse(courseId, username);
	
	        redirectAttributes.addFlashAttribute(
	                "successMessage",
	                "You have successfully enrolled in the course."
	        );
	
	    } catch (IllegalArgumentException e) {
	
	        redirectAttributes.addFlashAttribute(
	                "errorMessage",
	                "Course not found."
	        );
	
	    } catch (IllegalStateException e) {
	
	        redirectAttributes.addFlashAttribute(
	                "errorMessage",
	                "Enrollment is not available for this course."
	        );
	
	    } catch (HttpClientErrorException.Conflict e) {
	
	        redirectAttributes.addFlashAttribute(
	                "errorMessage",
	                "You are already enrolled in this course."
	        );
	
	    } catch (HttpClientErrorException e) {
	
	        redirectAttributes.addFlashAttribute(
	                "errorMessage",
	                "Enrollment request rejected by the service."
	        );
	
	    } catch (ResourceAccessException e) {
	
	        redirectAttributes.addFlashAttribute(
	                "errorMessage",
	                "Enrollment service is unavailable. Please try again later."
	        );
	
	    } catch (RestClientException e) {
	
	        redirectAttributes.addFlashAttribute(
	                "errorMessage",
	                "An unexpected enrollment service error occurred."
	        );
	    }
	
	    return "redirect:/catalog";
	}

    

	@GetMapping("/my-courses")
	public String showMyCourses(
	        Authentication authentication,
	        Model model) {
	
	    String username = authentication.getName();
	
	    try {
	        List<MyCourseView> enrollments =
	                enrollmentService.getMyCourses(username);
	
	        model.addAttribute("enrollments", enrollments);
	        model.addAttribute("serviceUnavailable", false);
	
	    } catch (RestClientException | IllegalStateException e) {
	
	        model.addAttribute("enrollments", List.of());
	        model.addAttribute("serviceUnavailable", true);
	    }
	
	    return "my-courses";
	}


	@PostMapping("/my-courses/{enrollmentId}/cancel")
	public String cancelEnrollment(
	        @PathVariable Long enrollmentId,
	        Authentication authentication,
	        RedirectAttributes redirectAttributes) {
	
	    try {
	        enrollmentService.cancelMyEnrollment(
	                enrollmentId,
	                authentication.getName()
	        );
	
	        redirectAttributes.addFlashAttribute(
	                "successMessage",
	                "Your enrollment has been cancelled."
	        );
	
	    } catch (AccessDeniedException e) {
	        throw e;
	
	    } catch (HttpClientErrorException.NotFound e) {
	
	        redirectAttributes.addFlashAttribute(
	                "errorMessage",
	                "Enrollment not found."
	        );
	
	    } catch (IllegalStateException e) {
	
	        redirectAttributes.addFlashAttribute(
	                "errorMessage",
	                "Enrollment cannot be cancelled in its current state."
	        );
	
	    } catch (HttpClientErrorException e) {
	
	        redirectAttributes.addFlashAttribute(
	                "errorMessage",
	                "Cancellation request rejected by the service."
	        );
	
	    } catch (ResourceAccessException e) {
	
	        redirectAttributes.addFlashAttribute(
	                "errorMessage",
	                "Enrollment services are temporarily unavailable. Please try again later."
	        );
	
	    } catch (RestClientException e) {
	
	        redirectAttributes.addFlashAttribute(
	                "errorMessage",
	                "An unexpected enrollment service error occurred."
	        );
	    }
	
	    return "redirect:/my-courses";
	}


}
