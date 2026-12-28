package com.assessment.courseregistration.dto;

public record EnrollmentResponse(
        String status,
        String message,
        String learnerId,
        String offeringId
) {
}