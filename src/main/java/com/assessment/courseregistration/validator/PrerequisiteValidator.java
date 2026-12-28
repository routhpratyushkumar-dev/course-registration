package com.assessment.courseregistration.validator;

import org.springframework.stereotype.Component;

import com.assessment.courseregistration.model.CourseOffering;
import com.assessment.courseregistration.model.Learner;

@Component
public class PrerequisiteValidator {

    public boolean isEligible(
            Learner learner,
            CourseOffering offering) {

        if (!offering.hasPrerequisite()) {
            return true;
        }

        return learner.completedCourseIds()
                .contains(offering.prerequisiteCourseId());
    }
}