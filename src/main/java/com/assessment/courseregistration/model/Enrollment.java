package com.assessment.courseregistration.model;

import java.time.Instant;

public record Enrollment(
        String offeringId,
        String learnerId,
        Instant enrolledAt
) {
    public Enrollment {
        if (offeringId == null || offeringId.isBlank()) {
            throw new IllegalArgumentException("Offering ID is required");
        }

        if (learnerId == null || learnerId.isBlank()) {
            throw new IllegalArgumentException("Learner ID is required");
        }

        if (enrolledAt == null) {
            throw new IllegalArgumentException("Enrollment time is required");
        }
    }
}