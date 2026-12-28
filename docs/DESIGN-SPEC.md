
# Course Registration — Design Specification

## 1. Objective

Implement a focused course-registration feature supporting:
- Learner enrollment.
- Course capacity validation.
- FIFO waitlisting.
- Enrollment cancellation.
- Automatic waitlist promotion.

The implementation is limited to one course offering and uses Java 17, Spring Boot and an in-memory repository.

## 2. Scope and assumptions

### In scope
- One course offering.
- Learner prerequisite validation.
- Enrollment and dropping.
- Duplicate prevention.
- FIFO waitlist promotion.
- REST APIs.
- Automated functional and concurrency tests.

### Out of scope
- Authentication and authorization.
- Database persistence.
- Multiple course offerings management workflows.
- Payments and notifications.
- Frontend implementation.
- Distributed deployment.

### Business assumptions
1. A learner must complete the configured prerequisite before enrollment.
2. A learner can be enrolled or waitlisted only once per offering.
3. A learner who is ineligible cannot join the waitlist.
4. Waitlist order follows insertion order (FIFO).
5. Eligibility is rechecked when promotion occurs.
6. If a waitlisted learner becomes ineligible, that learner is removed and the next eligible learner is considered.
7. A learner cannot drop an enrollment that does not exist.

## 3. Architecture

The application follows a simple layered architecture.

Controller → Service → Repository

Supporting components:
- Model: CourseOffering, Learner, Enrollment, WaitlistEntry.
- Validator: PrerequisiteValidator.
- DTO: EnrollmentResponse, DropResponse.
- Config: DemoDataInitializer.

### Responsibilities

**EnrollmentController**
- Exposes REST endpoints.
- Delegates business operations to the service.
- Maps service results to HTTP responses.

**EnrollmentService**
- Coordinates enrollment and drop operations.
- Enforces business rules.
- Checks capacity and duplicates.
- Handles FIFO promotion.

**CourseRegistrationRepository**
- Stores offerings, learners, enrollments and waitlists in memory.
- Maintains waitlist insertion order using LinkedHashMap.

**PrerequisiteValidator**
- Determines whether a learner satisfies the offering prerequisite.

## 4. Data model

### CourseOffering
- offeringId
- courseId
- capacity
- prerequisiteCourseId

### Learner
- learnerId
- name
- completedCourseIds

### Enrollment
- offeringId
- learnerId
- enrolledAt

### WaitlistEntry
- offeringId
- learnerId
- queuedAt

## 5. REST API design

| Method | Endpoint | Purpose |
|---|---|---|
| POST | /api/offerings/{offeringId}/enroll/{learnerId} | Enroll or waitlist learner |
| DELETE | /api/offerings/{offeringId}/enroll/{learnerId} | Drop enrollment and promote |
| GET | /api/offerings/{offeringId}/enrollments | Retrieve enrollments |
| GET | /api/offerings/{offeringId}/waitlist | Retrieve waitlist |

## 6. Core business rules

### Enrollment
1. Verify offering exists.
2. Verify learner exists.
3. Reject duplicate enrollment.
4. Reject duplicate waitlist entry.
5. Validate prerequisite.
6. If capacity is available, enroll learner.
7. Otherwise, add learner to waitlist.

### Drop and promotion
1. Verify offering and learner exist.
2. Verify learner is currently enrolled.
3. Remove enrollment.
4. Examine waitlist entries in FIFO order.
5. Revalidate each learner's prerequisite.
6. Remove ineligible entries.
7. Promote the first eligible learner.
8. Stop after one successful promotion.

## 7. Invariants

- Enrollment count must never exceed offering capacity.
- A learner cannot be enrolled and waitlisted simultaneously.
- A learner cannot have duplicate enrollment or waitlist records.
- Promotion must follow FIFO order among eligible learners.
- An unsuccessful drop must not modify enrollment state.
- An ineligible learner must never be enrolled or promoted.

## 8. Concurrency strategy

The EnrollmentService uses synchronized enrollment and drop methods.

This serializes complete enrollment and promotion workflows within a single JVM instance.

Repository methods are also synchronized to protect individual in-memory operations.

Limitation: Java synchronization does not provide distributed locking across multiple application instances. A production database-backed implementation would require transaction management and appropriate locking or atomic constraints.

## 9. Persistence strategy

The current implementation uses in-memory Java collections:
- HashMap for offerings and learners.
- LinkedHashMap for enrollments and waitlists.

Advantages:
- Simple implementation.
- No external infrastructure.
- Easy to run and test.

Limitation:
- Data is lost when the application restarts.
- Not suitable for multi-instance production deployment.

## 10. Verification

Automated tests cover:
- Enrollment when capacity is available.
- Waitlisting when capacity is full.
- Duplicate enrollment and waitlist requests.
- FIFO promotion.
- Ineligible learner removal during promotion.
- Prerequisite failure.
- Invalid and repeated drops.
- Unknown offering and learner.
- Concurrent enrollment requests.

The test suite completed successfully with 12 tests, zero failures and zero errors.

REST API verification also confirmed enrollment, waitlisting, dropping, promotion and final state retrieval.

## 11. Future improvements

- Introduce database persistence.
- Use database transactions and row-level locking.
- Add request validation and centralized exception handling.
- Add authentication and authorization.
- Add API integration tests.
- Add observability and structured logging.
- Support multiple course offerings.
