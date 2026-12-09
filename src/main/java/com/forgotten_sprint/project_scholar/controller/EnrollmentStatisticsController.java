
package com.forgotten_sprint.project_scholar.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.client.RestClientException;

import com.forgotten_sprint.project_scholar.dto.EnrollmentStatisticsResponse;
import com.forgotten_sprint.project_scholar.repository.CourseRepository;
import com.forgotten_sprint.project_scholar.service.EnrollmentClientService;

@Controller
public class EnrollmentStatisticsController {

    private final EnrollmentClientService enrollmentClientService;
    private final CourseRepository courseRepository;

    public EnrollmentStatisticsController(
            EnrollmentClientService enrollmentClientService,
            CourseRepository courseRepository) {

        this.enrollmentClientService = enrollmentClientService;
        this.courseRepository = courseRepository;
    }

    @GetMapping("/enrollment-statistics")
    public String showStatistics(Model model) {

        try {
            List<EnrollmentStatisticsResponse> remoteStatistics =
                    enrollmentClientService.getEnrollmentStatistics();

            List<EnrollmentStatisticsView> statistics =
                    new ArrayList<>();

            for (EnrollmentStatisticsResponse item : remoteStatistics) {

                String courseTitle = courseRepository
                        .findById(item.getCourseId())
                        .map(course -> course.getTitle())
                        .orElse("Course information unavailable");

                statistics.add(new EnrollmentStatisticsView(
                        item.getCourseId(),
                        item.getTotalEnrollments(),
                        courseTitle
                ));
            }

            model.addAttribute("statistics", statistics);
            model.addAttribute("serviceUnavailable", false);

        } catch (RestClientException | IllegalStateException e) {

            model.addAttribute("statistics", List.of());
            model.addAttribute("serviceUnavailable", true);
        }

        return "enrollment-statistics";
    }

    public record EnrollmentStatisticsView(
            Long courseId,
            Long totalEnrollments,
            String courseTitle) {
    }
}
