package com.forgottensprint.project_scholar_enrollment_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.forgottensprint.project_scholar_enrollment_service.model.Enrollment;
import com.forgottensprint.project_scholar_enrollment_service.model.EnrollmentStatus;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    Optional<Enrollment> findByCourseIdAndUsername(Long courseId, String username);

    List<Enrollment> findByUsernameAndStatus(String username, EnrollmentStatus status);
    
    List<Enrollment> findByStatusOrderByCourseIdAsc(EnrollmentStatus status);
}
