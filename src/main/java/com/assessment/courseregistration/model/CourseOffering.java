package com.assessment.courseregistration.model;

public record CourseOffering(
        String offeringId,
        String courseId,
        int capacity,
        String prerequisiteCourseId
) {
    public CourseOffering {
        if (offeringId == null || offeringId.isBlank()) {
            throw new IllegalArgumentException("Offering ID is required");
        }

        if (courseId == null || courseId.isBlank()) {
            throw new IllegalArgumentException("Course ID is required");
        }

        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
    }

    public boolean hasPrerequisite() {
        return prerequisiteCourseId != null
                && !prerequisiteCourseId.isBlank();
    }
}