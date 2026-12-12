package com.forgottensprint.project_scholar_enrollment_service.service;

import com.forgottensprint.project_scholar_enrollment_service.dto.EnrollmentStatisticsResponse;
import com.forgottensprint.project_scholar_enrollment_service.exception.DuplicateEnrollmentException;
import com.forgottensprint.project_scholar_enrollment_service.exception.EnrollmentNotFoundException;
import com.forgottensprint.project_scholar_enrollment_service.exception.InvalidEnrollmentException;
import com.forgottensprint.project_scholar_enrollment_service.model.Enrollment;
import com.forgottensprint.project_scholar_enrollment_service.model.EnrollmentStatus;
import com.forgottensprint.project_scholar_enrollment_service.repository.EnrollmentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class EnrollmentService {

    private final EnrollmentRepository repository;

    public EnrollmentService(EnrollmentRepository repository) {
        this.repository = repository;
    }

    public List<Enrollment> getAllEnrollments() {
        return repository.findAll();
    }

    public Enrollment getEnrollmentById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EnrollmentNotFoundException(id));
    }

    public List<Enrollment> getActiveEnrollmentsForStudent(String username) {
        return repository.findByUsernameAndStatus(
                username,
                EnrollmentStatus.ACTIVE
        );
    }

    @Transactional
    public EnrollmentCreationResult createOrReactivate(
            Long courseId,
            String username) {

        if (courseId == null || courseId <= 0) {
            throw new InvalidEnrollmentException(
                    "Course ID must be a positive number."
            );
        }

        if (username == null || username.isBlank() || username.length() > 50) {
            throw new InvalidEnrollmentException(
                    "Username must contain between 1 and 50 characters."
            );
        }

        var existing = repository.findByCourseIdAndUsername(courseId, username);

        if (existing.isPresent()) {
            Enrollment enrollment = existing.get();

            if (enrollment.getStatus() == EnrollmentStatus.ACTIVE) {
                throw new DuplicateEnrollmentException();
            }

            enrollment.setStatus(EnrollmentStatus.ACTIVE);
            enrollment.setEnrolledAt(LocalDateTime.now());

            return new EnrollmentCreationResult(
                    repository.save(enrollment),
                    false
            );
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setCourseId(courseId);
        enrollment.setUsername(username);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollment.setEnrolledAt(LocalDateTime.now());

        return new EnrollmentCreationResult(
                repository.save(enrollment),
                true
        );
    }

    @Transactional
    public Enrollment updateStatus(Long id, EnrollmentStatus status) {

        if (status == null) {
            throw new InvalidEnrollmentException(
                    "Enrollment status cannot be empty."
            );
        }

        Enrollment enrollment = getEnrollmentById(id);

        if (enrollment.getStatus() == EnrollmentStatus.CANCELLED
                && status == EnrollmentStatus.ACTIVE) {
            enrollment.setEnrolledAt(LocalDateTime.now());
        }

        enrollment.setStatus(status);

        return repository.save(enrollment);
    }

    @Transactional
    public void deleteEnrollment(Long id) {

        Enrollment enrollment = getEnrollmentById(id);
        repository.delete(enrollment);
    }

    public List<EnrollmentStatisticsResponse> getStatistics() {

        List<Enrollment> activeEnrollments =
                repository.findByStatusOrderByCourseIdAsc(
                        EnrollmentStatus.ACTIVE
                );

        Map<Long, Long> counts = new TreeMap<>();

        for (Enrollment enrollment : activeEnrollments) {
            counts.merge(enrollment.getCourseId(), 1L, Long::sum);
        }

        return counts.entrySet()
                .stream()
                .map(entry -> new EnrollmentStatisticsResponse(
                        entry.getKey(),
                        entry.getValue()
                ))
                .toList();
    }
}