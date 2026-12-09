# Project Scholar — Enrollment API Contract

**Deliverable:** 3 — Microservices & REST APIs
**Team:** The Forgotten Sprint
**Contract Version:** 3.0
**Status:** Agreed design, pending implementation

## 1. System Architecture

Project Scholar will consist of two independent Spring Boot applications.

**Primary Application — Port 8080**

- Manages users, authentication, instructors and courses.
- Provides Thymeleaf pages and form actions.
- Validates the authenticated student and course eligibility.
- Calls the Enrollment Microservice using `RestTemplate`.
- Uses the existing H2 in-memory database.

**Enrollment Microservice — Port 8081**

- Manages enrollment records and their lifecycle.
- Provides a JSON REST API with GET, POST, PUT and DELETE.
- Calculates active enrollment statistics.
- Uses its own H2 in-memory database.
- Does not directly access the primary application's database.

The applications communicate using HTTP/JSON.

## 2. Enrollment Data Model

| Field        | Java Type        | JSON Type       |
| ------------ | ---------------- | --------------- |
| enrollmentId | Long             | Integer         |
| courseId     | Long             | Integer         |
| username     | String           | String          |
| status       | EnrollmentStatus | String          |
| enrolledAt   | LocalDateTime    | ISO-8601 string |

`EnrollmentStatus` has exactly two values:

- `ACTIVE`
- `CANCELLED`

Rules:

- `enrollmentId` is an auto-generated primary key.
- `courseId` must be positive.
- `username` must be nonblank and at most 50 characters.
- Username values must come from the main application's authenticated user. Usernames are treated as exact, case-sensitive identifiers.
- `status` is stored using `EnumType.STRING`.
- `enrolledAt` is assigned by the microservice when creating or reactivating an enrollment.
- The combination `(courseId, username)` must be unique in the database.
- There are no cross-service JPA foreign keys.

## 3. REST API — Enrollment Microservice

**Base URL:** `http://localhost:8081`

| Method | Endpoint                              | Description                                |
| ------ | ------------------------------------- | ------------------------------------------ |
| GET    | `/api/enrollments`                    | Get all enrollment records                 |
| GET    | `/api/enrollments/{id}`               | Get one enrollment                         |
| GET    | `/api/enrollments/student/{username}` | Get ACTIVE enrollments for a student       |
| POST   | `/api/enrollments`                    | Create or reactivate an enrollment         |
| PUT    | `/api/enrollments/{id}`               | Update enrollment status                   |
| DELETE | `/api/enrollments/{id}`               | Physically delete an enrollment            |
| GET    | `/api/enrollments/statistics`         | Count ACTIVE enrollments grouped by course |

The statistics endpoint must perform meaningful server-side calculation and return DTOs.

### Create Request

`POST /api/enrollments`

```json
{
  "courseId": 1,
  "username": "teststudent"
}
```

### Enrollment Response

```json
{
  "enrollmentId": 10,
  "courseId": 1,
  "username": "teststudent",
  "status": "ACTIVE",
  "enrolledAt": "2026-12-08T10:30:00"
}
```

### Status Update Request

`PUT /api/enrollments/10`

```json
{
  "status": "CANCELLED"
}
```

Only the status can be updated through PUT. The ID, courseId and username must remain unchanged.

### Statistics Response

`GET /api/enrollments/statistics`

```json
[
  {
    "courseId": 1,
    "totalEnrollments": 12
  },
  {
    "courseId": 2,
    "totalEnrollments": 7
  }
]
```

Results must include only courses with at least one ACTIVE enrollment, sorted by courseId ascending. An empty result is `[]`.

## 4. HTTP Status Codes

| Situation                        | Status          |
| -------------------------------- | --------------- |
| New enrollment created           | 201 Created     |
| Cancelled enrollment reactivated | 200 OK          |
| Duplicate ACTIVE enrollment      | 409 Conflict    |
| Invalid input                    | 400 Bad Request |
| Unknown enrollment ID            | 404 Not Found   |
| Successful GET / PUT             | 200 OK          |
| Successful DELETE                | 204 No Content  |

Error response:

```json
{
  "code": "ALREADY_ENROLLED",
  "message": "You are already enrolled in this course."
}
```

Supported business error codes:

- `ALREADY_ENROLLED`
- `ENROLLMENT_NOT_FOUND`
- `INVALID_ENROLLMENT`
- `INVALID_STATUS`

Do not expose internal exception messages or stack traces in API responses.

## 5. Enrollment Business Rules

1. A student may have only one enrollment record per course.
2. A new enrollment starts as ACTIVE.
3. A duplicate ACTIVE enrollment is rejected.
4. A CANCELLED enrollment may be reactivated by POST.
5. Reactivation updates its activation timestamp.
6. Student cancellation sets the status to CANCELLED.
7. Only ACTIVE enrollments appear in My Courses.
8. Only ACTIVE enrollments count toward statistics.
9. DELETE physically removes an enrollment for REST CRUD demonstration; students use cancellation instead.
10. The microservice does not independently manage or validate Course and User entities.

## 6. Course Eligibility

The primary application must validate courses before submitting enrollment requests.

| CourseStatus     | Can Enroll? |
| ---------------- | ----------- |
| ACTIVE           | Yes         |
| INACTIVE         | No          |
| COMPLETED        | No          |
| Course not found | No          |

Additional decisions:

- No course start/end date restrictions.
- No `maxStudents` capacity enforcement for this deliverable.
- An existing enrollment is not automatically cancelled when a course becomes INACTIVE or COMPLETED.
- A student may cancel an existing enrollment even when the course is no longer ACTIVE.
- UI restrictions must always be backed by server-side validation.

## 7. Primary Application Routes

**Base URL:** `http://localhost:8080`

| Method | Route                               | Access  |
| ------ | ----------------------------------- | ------- |
| GET    | `/catalog`                          | PUBLIC  |
| POST   | `/courses/{courseId}/enroll`        | STUDENT |
| GET    | `/my-courses`                       | STUDENT |
| POST   | `/my-courses/{enrollmentId}/cancel` | STUDENT |
| GET    | `/enrollment-statistics`            | ADMIN   |

Browser POST requests must use CSRF protection.

The primary application must obtain the username from Spring Security rather than accepting an editable username field from the browser.

Before cancellation, the backend must retrieve the enrollment and verify ownership.

## 8. Frontend Model Contract

### `my-courses.html`

Model attributes:

- `enrollments`: List of MyCourseView objects.
- `serviceUnavailable`: boolean.

MyCourseView fields:

- `enrollmentId`: Long
- `courseId`: Long
- `courseCode`: String
- `title`: String
- `category`: String
- `enrolledAt`: LocalDateTime
- `courseAvailable`: boolean

Missing courses must display an unavailable-information message rather than causing a page error.

### `enrollment-statistics.html`

Model attributes:

- `statistics`: list of statistics rows.
- `serviceUnavailable`: boolean.

Statistics row fields:

- `courseId`: Long
- `totalEnrollments`: Long
- `courseTitle`: String, nullable when course information is unavailable.

### Flash Messages

Use these exact names:

- `successMessage`
- `errorMessage`

Messages:

- Successful enrollment: "You have successfully enrolled in the course."
- Duplicate enrollment: "You are already enrolled in this course."
- Successful cancellation: "Your enrollment has been cancelled."
- Ineligible course: "Enrollment is not available for this course."
- No enrollments: "You are not enrolled in any courses yet."
- Remote outage: "Enrollment services are temporarily unavailable. Please try again later."

An unavailable service must not be presented as an empty enrollment list.

## 9. Error Handling

The main application must handle `RestClientException` and distinguish:

- Business/validation errors, including 400, 404 and 409.
- Connection or response failures that make the remote result unavailable.

Do not automatically retry a timed-out enrollment or cancellation request.

The primary application must continue serving its existing public pages, catalog, login and course-management features while the microservice is offline.

## 10. Security Boundaries

- STUDENT can enroll, view their own enrollments and cancel their own enrollments.
- ADMIN can view enrollment statistics.
- INSTRUCTOR and ADMIN do not automatically receive STUDENT-only functionality.
- Use the authenticated principal's username.
- Protect browser POST operations with CSRF.
- Do not expose unrestricted enrollment records through student-facing primary-app routes.
- The microservice is intended to be local/trusted for the classroom demo. Direct calls to an unprotected microservice are outside the main app's Spring Security protections; do not deploy it publicly without service-level authentication and authorization.

## 11. Data Persistence and Demo Reset

Both applications use separate H2 in-memory databases.

- Primary database: `jdbc:h2:mem:projectscholardb`
- Microservice database: `jdbc:h2:mem:enrollmentdb`

Records do not survive JVM restarts.

For the final demo:

- Use matching sample course identifiers.
- Keep initialization deterministic.
- Reset both services together when necessary.
- Avoid preserving enrollment records across a reset of the primary application's course/user data.
- Document startup order and reset behavior in README.

## 12. Team Ownership

**Andrés**

- Shared contract and main-app DTOs.
- RestTemplate configuration and client.
- Main-app enrollment controllers.
- Course eligibility and user ownership checks.
- Security rules and remote error handling.
- Integration and authorization tests.

**Jakob**

- Independent microservice project.
- Enrollment entity, repository, service and REST controllers.
- H2 and startup data.
- CRUD, statistics, validations and API tests.

**Sofía**

- Catalog enrollment action.
- My Courses page.
- Enrollment statistics page.
- Navigation, UI messages and Bootstrap design.
- Frontend refinements.

## 13. Compatibility Rules

- Do not rename endpoints, fields, enums or response attributes without team approval.
- Do not create duplicate Spring MVC mappings.
- Do not make the frontend call port 8081 directly.
- Do not introduce cross-database JPA relationships.
- Do not replace RestTemplate with another client.
- Keep all API DTO fields and types aligned with this contract.
- Test functionality before submitting Pull Requests.
- Preserve existing Deliverables 1 and 2 functionality.

**Any contract change must be reviewed by all three team members before implementation.**
