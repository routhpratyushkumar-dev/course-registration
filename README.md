# Course Registration and Waitlist Management

A focused Java 17 and Spring Boot application implementing course enrollment, prerequisite validation, capacity management, FIFO waitlisting and automatic promotion when an enrolled learner drops a course.

## 1. Technology Stack

- Java 17
- Spring Boot
- Spring Web
- Maven
- JUnit 5
- In-memory Java collections
- REST APIs

## 2. Features

- Enroll learners when seats are available.
- Add eligible learners to a waitlist when capacity is full.
- Prevent duplicate enrollment and waitlist entries.
- Validate course prerequisites.
- Drop existing enrollments.
- Automatically promote the earliest eligible waitlisted learner.
- Skip and remove ineligible learners during promotion.
- Protect enrollment and promotion workflows against concurrent requests within a single JVM.

## 3. Architecture

```text
com.assessment.courseregistration
│
├── config
│   └── DemoDataInitializer.java
│
├── controller
│   └── EnrollmentController.java
│
├── dto
│   ├── EnrollmentResponse.java
│   └── DropResponse.java
│
├── model
│   ├── CourseOffering.java
│   ├── Learner.java
│   ├── Enrollment.java
│   └── WaitlistEntry.java
│
├── repository
│   └── CourseRegistrationRepository.java
│
├── service
│   └── EnrollmentService.java
│
└── validator
    └── PrerequisiteValidator.java
```

## 4. Prerequisite and Waitlist Policy

- Learners must complete the configured prerequisite before enrollment.
- Ineligible learners cannot join the waitlist.
- Waitlist ordering is FIFO.
- Eligibility is rechecked when a seat becomes available.
- Ineligible waitlisted learners are removed, and the next eligible learner is considered.

## 5. REST API Endpoints

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/api/offerings/{offeringId}/enroll/{learnerId}` | Enroll or waitlist learner |
| DELETE | `/api/offerings/{offeringId}/enroll/{learnerId}` | Drop enrollment and trigger promotion |
| GET | `/api/offerings/{offeringId}/enrollments` | Retrieve enrolled learners |
| GET | `/api/offerings/{offeringId}/waitlist` | Retrieve waitlist |

## 6. Demo Data

The application initializes the following data:

| Offering ID | Course | Capacity | Prerequisite |
|---|---|---:|---|
| OFFERING-101 | JAVA-ADVANCED | 2 | JAVA-BASICS |

| Learner ID | Completed prerequisite |
|---|---|
| L1 | JAVA-BASICS |
| L2 | JAVA-BASICS |
| L3 | JAVA-BASICS |
| L4 | None |

## 7. Setup and Execution

### Prerequisites

- Java 17 or later
- Maven 3.9 or compatible version

### Run automated tests

```powershell
mvn clean test
```

### Start the application

```powershell
mvn spring-boot:run
```

The application starts on:

```text
http://localhost:8080
```

## 8. API Demonstration

Use a second PowerShell terminal after starting the application.

### Enroll L1

```powershell
Invoke-RestMethod -Method POST `
  -Uri "http://localhost:8080/api/offerings/OFFERING-101/enroll/L1"
```

### Enroll L2

```powershell
Invoke-RestMethod -Method POST `
  -Uri "http://localhost:8080/api/offerings/OFFERING-101/enroll/L2"
```

### Enroll L3 — expected WAITLISTED

```powershell
Invoke-RestMethod -Method POST `
  -Uri "http://localhost:8080/api/offerings/OFFERING-101/enroll/L3"
```

### Drop L1 — expected promotion of L3

```powershell
Invoke-RestMethod -Method DELETE `
  -Uri "http://localhost:8080/api/offerings/OFFERING-101/enroll/L1"
```

### Retrieve enrollments

```powershell
Invoke-RestMethod -Method GET `
  -Uri "http://localhost:8080/api/offerings/OFFERING-101/enrollments"
```

### Retrieve waitlist

```powershell
Invoke-RestMethod -Method GET `
  -Uri "http://localhost:8080/api/offerings/OFFERING-101/waitlist"
```

## 9. Test Results

Latest reported automated test execution:

```text
Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Functional and concurrent enrollment scenarios are included in the test suite.

## 10. Documentation

Additional project documentation:

- `docs/DESIGN-SPEC.md` — Architecture, data model, invariants, concurrency and business rules.
- `docs/AI-USAGE-LOG.md` — AI-assisted engineering activities, decisions and verification evidence.

## 11. Limitations

- Data is stored in memory and is lost when the application restarts.
- Synchronization protects operations within one JVM only.
- No database transaction or distributed locking is implemented.
- Authentication and authorization are outside the current scope.

The implementation is intentionally limited to the assessment's single-offering use case.