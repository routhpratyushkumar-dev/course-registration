# AI Usage and Engineering Decision Log

## 1. Overview

AI-assisted engineering tools were used during the development of the Course Registration and Waitlist Management feature to accelerate requirement analysis, solution design, implementation and test development.

The engineering approach was to use AI as a development assistant while retaining responsibility for architecture, business-rule decisions, implementation review and verification.

The final solution was evaluated against the assessment acceptance criteria, with particular attention to enrollment capacity, prerequisite eligibility, duplicate prevention, FIFO promotion and concurrent requests.

## 2. Engineering Activities and AI Assistance

| Engineering activity | AI assistance | Engineering decision |
|---|---|---|
| Requirement analysis | Decomposed the assessment into functional requirements, acceptance criteria and deliverables. | Used the assessment scope to define implementation priorities. |
| Architecture design | Suggested a layered Spring Boot architecture. | Adopted Controller, Service, Repository and Validator separation. |
| Domain modelling | Suggested domain objects for offerings, learners, enrollments and waitlist entries. | Adopted a minimal domain model without unnecessary abstractions. |
| Business logic | Assisted with enrollment, dropping, prerequisite validation and promotion workflows. | Reviewed the workflows against capacity and eligibility invariants. |
| Waitlist management | Suggested FIFO ordering using LinkedHashMap. | Adopted insertion-order tracking for predictable promotion. |
| Concurrency handling | Suggested synchronized service-level operations. | Adopted JVM-level synchronization for the single-instance implementation. |
| REST API development | Assisted with endpoint structure and HTTP response mapping. | Kept controllers thin and delegated business rules to the service layer. |
| Automated testing | Suggested functional and concurrency test scenarios. | Incorporated tests to validate the critical business workflows. |

## 3. Representative AI-Assisted Engineering Requests

The following are representative summaries of the development requests made during the project.

### Requirement analysis
Objective: Understand the assessment expectations, scope boundaries, acceptance criteria and required deliverables.

Outcome: Defined a focused implementation rather than building an unnecessarily complex registration platform.

### Architecture and implementation
Objective: Develop the assessment using Java 17 and Spring Boot, with incremental implementation guidance.

Outcome: Established a layered architecture with an in-memory repository and a dedicated enrollment service.

### Business-rule implementation
Objective: Implement enrollment, dropping, prerequisite validation, duplicate prevention and FIFO waitlist promotion.

Outcome: Implemented the core registration workflow with explicit eligibility and promotion rules.

### Testing strategy
Objective: Cover available capacity, full capacity, duplicate requests, FIFO promotion, prerequisite failures, invalid drops and concurrent enrollment.

Outcome: Developed automated tests around the important business invariants.

### API implementation
Objective: Expose the registration functionality through REST endpoints.

Outcome: Implemented enrollment, drop, enrollment retrieval and waitlist retrieval endpoints.

## 4. Key Engineering Decisions and Rationale

### 4.1 Layered architecture

**Decision:** Separate the REST controller, business service, repository, domain model and prerequisite validator.

**Rationale:**
- Keeps business logic independent of HTTP concerns.
- Improves maintainability and testability.
- Makes future persistence changes easier.
- Avoids coupling the controller directly to business rules.

### 4.2 In-memory persistence

**Decision:** Use Java collections instead of introducing a database.

**Rationale:**

The assessment is intentionally limited to one course offering. An in-memory implementation keeps the solution focused and avoids unnecessary infrastructure.

HashMap is used for general lookup, while LinkedHashMap maintains waitlist insertion order.

**Trade-off:** Application data is lost on restart, and the implementation is not suitable for distributed production deployment.

### 4.3 FIFO waitlist promotion

**Decision:** Promote the earliest eligible learner.

**Rationale:**

Fairness requires preserving queue order. A learner who becomes ineligible after joining the waitlist should not block the remaining queue.

The implementation revalidates prerequisites during promotion, removes ineligible entries and continues until an eligible learner is found.

### 4.4 Concurrency handling

**Decision:** Synchronize the complete enrollment and drop workflows at the service layer.

**Rationale:**

Capacity checks and subsequent state changes must behave as one coordinated operation. Synchronization prevents concurrent requests within the same JVM from independently consuming the same available seat.

**Trade-off:** This is a single-JVM concurrency strategy. A production implementation would require database transactions, appropriate locking and protection against concurrent operations across multiple application instances.

### 4.5 REST API separation

**Decision:** Keep the controller responsible for HTTP request handling and response mapping.

**Rationale:**

The service remains independently testable, and business rules are not duplicated across API endpoints.

## 5. Review of AI-Assisted Output

AI-generated suggestions were evaluated against the assessment requirements before being incorporated.

The following considerations guided implementation decisions:

- Avoid introducing a database when the assessment permits an in-memory implementation.
- Maintain a single source of truth for enrollment and waitlist state.
- Prevent duplicate enrollment and waitlist records.
- Ensure enrollment count never exceeds course capacity.
- Revalidate prerequisite eligibility during promotion.
- Preserve FIFO ordering among eligible learners.
- Ensure unsuccessful drop requests do not modify registration state.
- Protect complete enrollment and promotion workflows against concurrent execution.

The implementation retained the proposed approaches where they met the requirements and documented the limitations of the simplified design.

## 6. Verification and Test Evidence

Verification was performed using Maven, automated JUnit tests and manual REST API execution through PowerShell.

### Automated test execution

Latest reported test result:

| Metric | Result |
|---|---:|
| Tests executed | 12 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build status | BUILD SUCCESS |

The test suite includes coverage for:

- Successful enrollment when capacity is available.
- Waitlisting when course capacity is full.
- Duplicate enrollment prevention.
- Duplicate waitlist prevention.
- FIFO promotion after an enrollment drop.
- Removal of learners who become ineligible.
- Prerequisite validation.
- Invalid and repeated drop requests.
- Unknown offering and learner requests.
- Concurrent enrollment requests.

### Manual REST API verification

The application was started successfully using Spring Boot on port 8080.

The following workflow was executed:

| Operation | Observed result |
|---|---|
| Enroll L1 | ENROLLED |
| Enroll L2 | ENROLLED |
| Enroll L3 when full | WAITLISTED |
| Drop L1 | DROPPED |
| Automatic promotion | L3 promoted |
| Final enrollment state | L2 and L3 |
| Final waitlist state | Empty |

The manual execution confirmed that the API workflow behaved consistently with the implemented business rules.

## 7. Limitations and Future Improvements

The current implementation intentionally prioritises the assessment requirements over production infrastructure.

Potential future improvements include:

1. Introduce PostgreSQL or MySQL persistence.
2. Implement transactional enrollment and promotion workflows.
3. Use database-level locking or atomic constraints for multi-instance concurrency.
4. Introduce centralized exception handling and structured error responses.
5. Add authentication and authorization.
6. Add API integration tests using MockMvc.
7. Introduce structured logging and application monitoring.
8. Extend support to multiple course offerings.

## 8. Conclusion

AI-assisted engineering accelerated requirement decomposition, implementation planning, code development and test design.

Engineering decisions were made with consideration for the assessment's scope, maintainability and correctness.

The final implementation was validated through automated tests and manual REST API execution, with all 12 reported automated tests passing.

The solution demonstrates a focused approach to AI-assisted software engineering while maintaining clear business rules, testability and documented technical trade-offs.