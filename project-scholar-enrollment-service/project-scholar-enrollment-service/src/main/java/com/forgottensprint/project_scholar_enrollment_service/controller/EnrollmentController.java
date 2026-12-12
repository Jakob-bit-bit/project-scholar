package com.forgottensprint.project_scholar_enrollment_service.controller;

import com.forgottensprint.project_scholar_enrollment_service.dto.EnrollmentRequest;
import com.forgottensprint.project_scholar_enrollment_service.dto.EnrollmentResponse;
import com.forgottensprint.project_scholar_enrollment_service.dto.EnrollmentStatusUpdateRequest;
import com.forgottensprint.project_scholar_enrollment_service.dto.EnrollmentStatisticsResponse;
import com.forgottensprint.project_scholar_enrollment_service.model.Enrollment;
import com.forgottensprint.project_scholar_enrollment_service.service.EnrollmentService;
import com.forgottensprint.project_scholar_enrollment_service.service.EnrollmentCreationResult;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService service;

    public EnrollmentController(EnrollmentService service) {
        this.service = service;
    }

    @GetMapping
    public List<EnrollmentResponse> getAllEnrollments() {
        return service.getAllEnrollments()
                .stream()
                .map(EnrollmentResponse::new)
                .toList();
    }

    @GetMapping("/{id}")
    public EnrollmentResponse getEnrollmentById(@PathVariable Long id) {
        return new EnrollmentResponse(service.getEnrollmentById(id));
    }

    @GetMapping("/student/{username}")
    public List<EnrollmentResponse> getStudentEnrollments(
            @PathVariable String username) {

        return service.getActiveEnrollmentsForStudent(username)
                .stream()
                .map(EnrollmentResponse::new)
                .toList();
    }

    @PostMapping
    public ResponseEntity<EnrollmentResponse> createEnrollment(
            @Valid @RequestBody EnrollmentRequest request) {

        EnrollmentCreationResult result = service.createOrReactivate(
                request.getCourseId(),
                request.getUsername()
        );

        EnrollmentResponse response =
                new EnrollmentResponse(result.getEnrollment());

        if (result.isCreated()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public EnrollmentResponse updateEnrollment(
            @PathVariable Long id,
            @Valid @RequestBody EnrollmentStatusUpdateRequest request) {

        Enrollment enrollment = service.updateStatus(
                id,
                request.getStatus()
        );

        return new EnrollmentResponse(enrollment);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEnrollment(@PathVariable Long id) {

        service.deleteEnrollment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/statistics")
    public List<EnrollmentStatisticsResponse> getStatistics() {
        return service.getStatistics();
    }
}