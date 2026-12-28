
package com.assessment.courseregistration.controller;

import com.assessment.courseregistration.dto.DropResponse;
import com.assessment.courseregistration.dto.EnrollmentResponse;
import com.assessment.courseregistration.model.Enrollment;
import com.assessment.courseregistration.model.WaitlistEntry;
import com.assessment.courseregistration.repository.CourseRegistrationRepository;
import com.assessment.courseregistration.service.EnrollmentService;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/offerings")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final CourseRegistrationRepository repository;

    public EnrollmentController(
            EnrollmentService enrollmentService,
            CourseRegistrationRepository repository) {
        this.enrollmentService = enrollmentService;
        this.repository = repository;
    }

    @PostMapping("/{offeringId}/enroll/{learnerId}")
    public ResponseEntity<EnrollmentResponse> enroll(
            @PathVariable String offeringId,
            @PathVariable String learnerId) {

        EnrollmentResponse response =
                enrollmentService.enroll(offeringId, learnerId);

        return switch (response.status()) {
            case "ENROLLED" -> ResponseEntity.ok(response);
            case "WAITLISTED" -> ResponseEntity.status(202).body(response);
            case "ALREADY_ENROLLED", "ALREADY_WAITLISTED" ->
                    ResponseEntity.status(409).body(response);
            default -> ResponseEntity.badRequest().body(response);
        };
    }

    @DeleteMapping("/{offeringId}/enroll/{learnerId}")
    public ResponseEntity<DropResponse> drop(
            @PathVariable String offeringId,
            @PathVariable String learnerId) {

        DropResponse response =
                enrollmentService.drop(offeringId, learnerId);

        return switch (response.status()) {
            case "DROPPED" -> ResponseEntity.ok(response);
            case "NOT_ENROLLED" -> ResponseEntity.status(409).body(response);
            default -> ResponseEntity.badRequest().body(response);
        };
    }

    @GetMapping("/{offeringId}/enrollments")
    public ResponseEntity<Map<String, Enrollment>> getEnrollments(
            @PathVariable String offeringId) {

        if (repository.findOffering(offeringId).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(repository.getEnrollments(offeringId));
    }

    @GetMapping("/{offeringId}/waitlist")
    public ResponseEntity<Map<String, WaitlistEntry>> getWaitlist(
            @PathVariable String offeringId) {

        if (repository.findOffering(offeringId).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(repository.getWaitlist(offeringId));
    }
}
