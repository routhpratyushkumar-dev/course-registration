
package com.assessment.courseregistration.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.assessment.courseregistration.dto.DropResponse;
import com.assessment.courseregistration.dto.EnrollmentResponse;
import com.assessment.courseregistration.model.CourseOffering;
import com.assessment.courseregistration.model.Learner;
import com.assessment.courseregistration.repository.CourseRegistrationRepository;
import com.assessment.courseregistration.validator.PrerequisiteValidator;

class EnrollmentServiceTest {

    private CourseRegistrationRepository repository;
    private EnrollmentService enrollmentService;

    private static final String OFFERING_ID = "OFFERING-101";
    private static final String PREREQUISITE = "JAVA-101";

    @BeforeEach
    void setUp() {
        repository = new CourseRegistrationRepository();

        enrollmentService = new EnrollmentService(
                repository,
                new PrerequisiteValidator()
        );

        repository.saveOffering(new CourseOffering(
                OFFERING_ID,
                "JAVA-ADVANCED",
                1,
                PREREQUISITE
        ));

        repository.saveLearner(eligibleLearner("L1"));
        repository.saveLearner(eligibleLearner("L2"));
        repository.saveLearner(eligibleLearner("L3"));
        repository.saveLearner(ineligibleLearner("L4"));
    }

    private Learner eligibleLearner(String learnerId) {
        return new Learner(
                learnerId,
                "Learner " + learnerId,
                Set.of(PREREQUISITE)
        );
    }

    private Learner ineligibleLearner(String learnerId) {
        return new Learner(
                learnerId,
                "Learner " + learnerId,
                Set.of()
        );
    }

    @Test
    void shouldEnrollLearnerWhenCapacityIsAvailable() {
        EnrollmentResponse response =
                enrollmentService.enroll(OFFERING_ID, "L1");

        assertEquals("ENROLLED", response.status());
        assertTrue(repository.isEnrolled(OFFERING_ID, "L1"));
        assertEquals(1, repository.getEnrollments(OFFERING_ID).size());
    }

    @Test
    void shouldAddEligibleLearnerToWaitlistWhenCourseIsFull() {
        enrollmentService.enroll(OFFERING_ID, "L1");

        EnrollmentResponse response =
                enrollmentService.enroll(OFFERING_ID, "L2");

        assertEquals("WAITLISTED", response.status());
        assertTrue(repository.isWaitlisted(OFFERING_ID, "L2"));
        assertEquals(1, repository.getEnrollments(OFFERING_ID).size());
    }

    @Test
    void shouldNotCreateDuplicateEnrollmentOrWaitlistEntry() {
        enrollmentService.enroll(OFFERING_ID, "L1");

        EnrollmentResponse duplicateEnrollment =
                enrollmentService.enroll(OFFERING_ID, "L1");

        enrollmentService.enroll(OFFERING_ID, "L2");

        EnrollmentResponse duplicateWaitlist =
                enrollmentService.enroll(OFFERING_ID, "L2");

        assertEquals("ALREADY_ENROLLED", duplicateEnrollment.status());
        assertEquals("ALREADY_WAITLISTED", duplicateWaitlist.status());

        assertEquals(1, repository.getEnrollments(OFFERING_ID).size());
        assertEquals(1, repository.getWaitlist(OFFERING_ID).size());
    }

    @Test
    void shouldPromoteEarliestEligibleWaitlistedLearnerAfterDrop() {
        enrollmentService.enroll(OFFERING_ID, "L1");
        enrollmentService.enroll(OFFERING_ID, "L2");
        enrollmentService.enroll(OFFERING_ID, "L3");

        DropResponse response =
                enrollmentService.drop(OFFERING_ID, "L1");

        assertEquals("DROPPED", response.status());
        assertEquals("L2", response.promotedLearnerId());

        assertFalse(repository.isEnrolled(OFFERING_ID, "L1"));
        assertTrue(repository.isEnrolled(OFFERING_ID, "L2"));
        assertTrue(repository.isWaitlisted(OFFERING_ID, "L3"));
    }

    @Test
    void shouldSkipLearnerWhoBecomesIneligibleAndPromoteNextEligibleLearner() {
        enrollmentService.enroll(OFFERING_ID, "L1");
        enrollmentService.enroll(OFFERING_ID, "L2");
        enrollmentService.enroll(OFFERING_ID, "L3");

        // L2 loses prerequisite eligibility before promotion.
        repository.saveLearner(ineligibleLearner("L2"));

        DropResponse response =
                enrollmentService.drop(OFFERING_ID, "L1");

        assertEquals("DROPPED", response.status());
        assertEquals("L3", response.promotedLearnerId());

        assertFalse(repository.isWaitlisted(OFFERING_ID, "L2"));
        assertTrue(repository.isEnrolled(OFFERING_ID, "L3"));
    }

    @Test
    void shouldRejectLearnerWhoHasNotCompletedPrerequisite() {
        EnrollmentResponse response =
                enrollmentService.enroll(OFFERING_ID, "L4");

        assertEquals("INELIGIBLE", response.status());
        assertFalse(repository.isEnrolled(OFFERING_ID, "L4"));
        assertFalse(repository.isWaitlisted(OFFERING_ID, "L4"));
    }

    @Test
    void shouldRejectDropWhenLearnerIsNotEnrolled() {
        DropResponse response =
                enrollmentService.drop(OFFERING_ID, "L1");

        assertEquals("NOT_ENROLLED", response.status());
        assertEquals(0, repository.getEnrollments(OFFERING_ID).size());
    }

    @Test
    void shouldRejectRepeatedDropWithoutChangingEnrollmentState() {
        enrollmentService.enroll(OFFERING_ID, "L1");

        DropResponse firstDrop =
                enrollmentService.drop(OFFERING_ID, "L1");

        DropResponse secondDrop =
                enrollmentService.drop(OFFERING_ID, "L1");

        assertEquals("DROPPED", firstDrop.status());
        assertEquals("NOT_ENROLLED", secondDrop.status());
        assertEquals(0, repository.getEnrollments(OFFERING_ID).size());
    }

    @Test
    void shouldRejectUnknownOffering() {
        EnrollmentResponse response =
                enrollmentService.enroll("UNKNOWN", "L1");

        assertEquals("REJECTED", response.status());
        assertEquals(0, repository.getEnrollments(OFFERING_ID).size());
    }

    @Test
    void shouldRejectUnknownLearner() {
        EnrollmentResponse response =
                enrollmentService.enroll(OFFERING_ID, "UNKNOWN");

        assertEquals("REJECTED", response.status());
        assertEquals(0, repository.getEnrollments(OFFERING_ID).size());
    }


    @Test
    void shouldNotExceedCapacityWhenMultipleLearnersEnrollConcurrently()
            throws Exception {

        int numberOfLearners = 20;

        // Register 20 eligible learners.
        for (int i = 1; i <= numberOfLearners; i++) {
            String learnerId = "CONCURRENT-" + i;
            repository.saveLearner(eligibleLearner(learnerId));
        }

        ExecutorService executor =
                Executors.newFixedThreadPool(10);

        CountDownLatch startSignal = new CountDownLatch(1);

        List<Future<EnrollmentResponse>> futures =
                new ArrayList<>();

        try {
            for (int i = 1; i <= numberOfLearners; i++) {
                String learnerId = "CONCURRENT-" + i;

                futures.add(executor.submit(() -> {
                    startSignal.await();
                    return enrollmentService.enroll(
                            OFFERING_ID,
                            learnerId
                    );
                }));
            }

            // Release all submitted tasks together.
            startSignal.countDown();

            // Wait for all requests to finish.
            for (Future<EnrollmentResponse> future : futures) {
                future.get();
            }

            assertEquals(
                    1,
                    repository.getEnrollments(OFFERING_ID).size(),
                    "Enrollment count must not exceed course capacity"
            );

            assertEquals(
                    19,
                    repository.getWaitlist(OFFERING_ID).size(),
                    "Remaining eligible learners should be waitlisted"
            );

        } finally {
            executor.shutdownNow();
        }
    }
}
