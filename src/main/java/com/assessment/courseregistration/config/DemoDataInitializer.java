
package com.assessment.courseregistration.config;

import com.assessment.courseregistration.model.CourseOffering;
import com.assessment.courseregistration.model.Learner;
import com.assessment.courseregistration.repository.CourseRegistrationRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DemoDataInitializer implements CommandLineRunner {

    private final CourseRegistrationRepository repository;

    public DemoDataInitializer(CourseRegistrationRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {

        repository.saveOffering(new CourseOffering(
                "OFFERING-101",
                "JAVA-ADVANCED",
                2,
                "JAVA-BASICS"
        ));

        repository.saveLearner(new Learner(
                "L1", "Pratyush", Set.of("JAVA-BASICS")
        ));

        repository.saveLearner(new Learner(
                "L2", "Learner Two", Set.of("JAVA-BASICS")
        ));

        repository.saveLearner(new Learner(
                "L3", "Learner Three", Set.of("JAVA-BASICS")
        ));

        repository.saveLearner(new Learner(
                "L4", "Learner Four", Set.of()
        ));
    }
}
