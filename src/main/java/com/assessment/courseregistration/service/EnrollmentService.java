package com.assessment.courseregistration.service;

import java.time.Instant;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.assessment.courseregistration.dto.DropResponse;
import com.assessment.courseregistration.dto.EnrollmentResponse;
import com.assessment.courseregistration.model.CourseOffering;
import com.assessment.courseregistration.model.Enrollment;
import com.assessment.courseregistration.model.Learner;
import com.assessment.courseregistration.model.WaitlistEntry;
import com.assessment.courseregistration.repository.CourseRegistrationRepository;
import com.assessment.courseregistration.validator.PrerequisiteValidator;

@Service
public class EnrollmentService {

    private final CourseRegistrationRepository repository;
    private final PrerequisiteValidator prerequisiteValidator;

    public EnrollmentService(
            CourseRegistrationRepository repository,
            PrerequisiteValidator prerequisiteValidator) {

        this.repository = repository;
        this.prerequisiteValidator = prerequisiteValidator;
    }

    public synchronized EnrollmentResponse enroll(
            String offeringId,
            String learnerId) {

        // 1. Validate offering
        CourseOffering offering = repository
                .findOffering(offeringId)
                .orElse(null);

        if (offering == null) {
            return response(
                    "REJECTED",
                    "Course offering not found",
                    offeringId,
                    learnerId
            );
        }

        // 2. Validate learner
        Learner learner = repository
                .findLearner(learnerId)
                .orElse(null);

        if (learner == null) {
            return response(
                    "REJECTED",
                    "Learner not found",
                    offeringId,
                    learnerId
            );
        }

        // 3. Prevent duplicate enrollment
        if (repository.isEnrolled(offeringId, learnerId)) {
            return response(
                    "ALREADY_ENROLLED",
                    "Learner is already enrolled",
                    offeringId,
                    learnerId
            );
        }

        // 4. Prevent duplicate waitlist entries
        if (repository.isWaitlisted(offeringId, learnerId)) {
            return response(
                    "ALREADY_WAITLISTED",
                    "Learner is already on the waitlist",
                    offeringId,
                    learnerId
            );
        }

        // 5. Validate prerequisite
        if (!prerequisiteValidator.isEligible(learner, offering)) {
            return response(
                    "INELIGIBLE",
                    "Learner has not completed the required prerequisite",
                    offeringId,
                    learnerId
            );
        }

        // 6. Check available capacity
        Map<String, Enrollment> currentEnrollments =
                repository.getEnrollments(offeringId);

        if (currentEnrollments.size() < offering.capacity()) {

            Enrollment enrollment = new Enrollment(
                    offeringId,
                    learnerId,
                    Instant.now()
            );

            repository.addEnrollment(enrollment);

            return response(
                    "ENROLLED",
                    "Learner successfully enrolled",
                    offeringId,
                    learnerId
            );
        }

        // 7. Course is full - add learner to waitlist
        WaitlistEntry waitlistEntry = new WaitlistEntry(
                offeringId,
                learnerId,
                Instant.now()
        );

        repository.addToWaitlist(waitlistEntry);

        return response(
                "WAITLISTED",
                "Course is full. Learner added to waitlist",
                offeringId,
                learnerId
        );
    }

    public synchronized DropResponse drop(
        String offeringId,
        String learnerId) {

        // 1. Validate course offering
        CourseOffering offering = repository
                .findOffering(offeringId)
                .orElse(null);

        if (offering == null) {
            return new DropResponse(
                    "REJECTED",
                    "Course offering not found",
                    learnerId,
                    null,
                    offeringId
            );
        }

        // 2. Validate learner
        Learner learner = repository
                .findLearner(learnerId)
                .orElse(null);

        if (learner == null) {
            return new DropResponse(
                    "REJECTED",
                    "Learner not found",
                    learnerId,
                    null,
                    offeringId
            );
        }

        // 3. Check whether learner is enrolled
        if (!repository.isEnrolled(offeringId, learnerId)) {
            return new DropResponse(
                    "NOT_ENROLLED",
                    "Learner is not currently enrolled",
                    learnerId,
                    null,
                    offeringId
            );
        }

        // 4. Remove enrollment
        repository.removeEnrollment(offeringId, learnerId);

        // 5. Promote the next eligible learner
        String promotedLearnerId = promoteNextEligibleLearner(offering);

        String message = promotedLearnerId == null
                ? "Enrollment dropped. No eligible learner available for promotion"
                : "Enrollment dropped. Learner " + promotedLearnerId
                        + " successfully promoted";

        return new DropResponse(
                "DROPPED",
                message,
                learnerId,
                promotedLearnerId,
                offeringId
        );
    }

    private String promoteNextEligibleLearner(
        CourseOffering offering) {

        String offeringId = offering.offeringId();

        // Process waitlist in insertion order
        Map<String, WaitlistEntry> waitlist =
                repository.getWaitlist(offeringId);

        for (WaitlistEntry entry : waitlist.values()) {

            String learnerId = entry.learnerId();

            // Retrieve learner
            Learner learner = repository
                    .findLearner(learnerId)
                    .orElse(null);

            // Remove invalid or ineligible waitlist entries
            if (learner == null ||
                    !prerequisiteValidator.isEligible(learner, offering)) {

                repository.removeFromWaitlist(
                        offeringId,
                        learnerId
                );

                continue;
            }

            // Promote the first eligible learner
            Enrollment enrollment = new Enrollment(
                    offeringId,
                    learnerId,
                    Instant.now()
            );

            repository.addEnrollment(enrollment);

            repository.removeFromWaitlist(
                    offeringId,
                    learnerId
            );

            return learnerId;
        }

        // No eligible learner found
        return null;
    }

    private EnrollmentResponse response(
            String status,
            String message,
            String offeringId,
            String learnerId) {

        return new EnrollmentResponse(
                status,
                message,
                learnerId,
                offeringId
        );
    }
}