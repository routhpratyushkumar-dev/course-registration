package com.assessment.courseregistration.model;

import java.time.Instant;

public record WaitlistEntry(
        String offeringId,
        String learnerId,
        Instant queuedAt
) {
    public WaitlistEntry {
        if (offeringId == null || offeringId.isBlank()) {
            throw new IllegalArgumentException("Offering ID is required");
        }

        if (learnerId == null || learnerId.isBlank()) {
            throw new IllegalArgumentException("Learner ID is required");
        }

        if (queuedAt == null) {
            throw new IllegalArgumentException("Queue time is required");
        }
    }
}