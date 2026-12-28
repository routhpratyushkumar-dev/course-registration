package com.assessment.courseregistration.dto;

public record DropResponse(
        String status,
        String message,
        String droppedLearnerId,
        String promotedLearnerId,
        String offeringId
) {
}