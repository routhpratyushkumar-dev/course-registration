package com.assessment.courseregistration.model;

import java.util.Set;

public record Learner(
        String learnerId,
        String name,
        Set<String> completedCourseIds
) {
    public Learner {
        if (learnerId == null || learnerId.isBlank()) {
            throw new IllegalArgumentException("Learner ID is required");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Learner name is required");
        }

        completedCourseIds = completedCourseIds == null
                ? Set.of()
                : Set.copyOf(completedCourseIds);
    }
}