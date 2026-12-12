package com.forgottensprint.project_scholar_enrollment_service.config;

import com.forgottensprint.project_scholar_enrollment_service.model.Enrollment;
import com.forgottensprint.project_scholar_enrollment_service.model.EnrollmentStatus;
import com.forgottensprint.project_scholar_enrollment_service.repository.EnrollmentRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@ConditionalOnProperty(
    name = "enrollment.sample-data.enabled",
    havingValue = "true",
    matchIfMissing = true
)
public class EnrollmentDataLoader implements CommandLineRunner {

    private final EnrollmentRepository repository;

    public EnrollmentDataLoader(EnrollmentRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {

        createSampleEnrollment(1L, "demo_student_one", EnrollmentStatus.ACTIVE);
        createSampleEnrollment(2L, "demo_student_two", EnrollmentStatus.ACTIVE);
        createSampleEnrollment(1L, "demo_student_three", EnrollmentStatus.CANCELLED);
    }

    private void createSampleEnrollment(
            Long courseId,
            String username,
            EnrollmentStatus status) {

        if (repository.findByCourseIdAndUsername(courseId, username).isPresent()) {
            return;
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setCourseId(courseId);
        enrollment.setUsername(username);
        enrollment.setStatus(status);
        enrollment.setEnrolledAt(LocalDateTime.now());

        repository.save(enrollment);
    }
}