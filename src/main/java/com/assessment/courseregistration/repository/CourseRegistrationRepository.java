package com.assessment.courseregistration.repository;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.assessment.courseregistration.model.CourseOffering;
import com.assessment.courseregistration.model.Enrollment;
import com.assessment.courseregistration.model.Learner;
import com.assessment.courseregistration.model.WaitlistEntry;

@Repository
public class CourseRegistrationRepository {

    private final Map<String, CourseOffering> offerings =
            new HashMap<>();

    private final Map<String, Learner> learners =
            new HashMap<>();

    private final Map<String, LinkedHashMap<String, Enrollment>> enrollments =
            new HashMap<>();

    private final Map<String, LinkedHashMap<String, WaitlistEntry>> waitlists =
            new HashMap<>();

    public synchronized void saveOffering(CourseOffering offering) {
        offerings.put(offering.offeringId(), offering);
        enrollments.putIfAbsent(
                offering.offeringId(), new LinkedHashMap<>());
        waitlists.putIfAbsent(
                offering.offeringId(), new LinkedHashMap<>());
    }

    public synchronized void saveLearner(Learner learner) {
        learners.put(learner.learnerId(), learner);
    }

    public synchronized Optional<CourseOffering> findOffering(
            String offeringId) {
        return Optional.ofNullable(offerings.get(offeringId));
    }

    public synchronized Optional<Learner> findLearner(
            String learnerId) {
        return Optional.ofNullable(learners.get(learnerId));
    }

    public synchronized Map<String, Enrollment> getEnrollments(
            String offeringId) {
        return new LinkedHashMap<>(
                enrollments.getOrDefault(offeringId, new LinkedHashMap<>()));
    }

    public synchronized Map<String, WaitlistEntry> getWaitlist(
            String offeringId) {
        return new LinkedHashMap<>(
                waitlists.getOrDefault(offeringId, new LinkedHashMap<>()));
    }

    public synchronized void addEnrollment(Enrollment enrollment) {
        enrollments.get(enrollment.offeringId())
                .put(enrollment.learnerId(), enrollment);
    }

    public synchronized void removeEnrollment(
            String offeringId, String learnerId) {
        enrollments.get(offeringId).remove(learnerId);
    }

    public synchronized void addToWaitlist(WaitlistEntry entry) {
        waitlists.get(entry.offeringId())
                .put(entry.learnerId(), entry);
    }

    public synchronized void removeFromWaitlist(
            String offeringId, String learnerId) {
        waitlists.get(offeringId).remove(learnerId);
    }

    public synchronized boolean isEnrolled(
            String offeringId, String learnerId) {
        return enrollments.get(offeringId).containsKey(learnerId);
    }

    public synchronized boolean isWaitlisted(
            String offeringId, String learnerId) {
        return waitlists.get(offeringId).containsKey(learnerId);
    }
}