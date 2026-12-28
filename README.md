# Student Portal

Day 8 of the [30-day portfolio challenge](https://github.com/tigerhunyawr-droid) — a production-ready student portal in Java 17 + Spring Boot 3 with a React admin panel.

Manage students and courses, enrol students with a per-semester credit-hour cap, track attendance per class session, record marks and compute semester GPA and cumulative CGPA on the 4.0 scale, build a weekly timetable with conflict detection, and post notices. An admin dashboard shows totals, the average CGPA, low-attendance students and active notices.

## Features

- **Students** — full CRUD with a unique registration number (e.g. `L1F26BSSE0030`), programme, semester and status (`ACTIVE`, `SUSPENDED`, `ON_LEAVE`, `GRADUATED`). Search across name, registration number and programme; paged lists.
- **Courses** — full CRUD with code, title, credit hours, semester and instructor. Search and filter by semester.
- **Enrolments** — a student enrols in a course for a semester. Duplicates are rejected, suspended students cannot enrol, and enrolment stops at **18 credit hours per semester** (configurable with `PORTAL_MAX_CREDITS`). Dropping an enrolment frees its credit hours.
- **Attendance** — mark `PRESENT` / `ABSENT` / `LEAVE` per enrolment per session date. Re-marking the same date updates the record instead of duplicating it, and future dates are rejected. Attendance percentage is `PRESENT / all sessions`; students below **75%** (configurable) are flagged — see `GET /api/v1/attendance/low` and the dashboard.
- **Grades & CGPA** — record marks out of 100 and the letter grade is derived, never typed in: 85+ A, 80+ A-, 75+ B+, 70+ B, 65+ B-, 60+ C+, 50+ C, below 50 F. Grade points are A=4.0, A-=3.67, B+=3.33, B=3.0, B-=2.67, C+=2.33, C=2.0, F=0. Semester GPA and cumulative CGPA are credit-weighted; academic standing is `Dean's List` (>= 3.5), `Good Standing` (>= 3.0), `Satisfactory` (>= 2.0) or `Probation` (below 2.0). `GET /api/v1/enrolments/students/{id}/academic-record` returns the full transcript.
- **Timetable** — weekly class slots per course (day of week, start/end time, room). Adding a slot that overlaps another slot of the same course on the same day is rejected, as is double-booking a room. Adjacent slots are fine. `GET /api/v1/timetable/students/{id}` gives one student's own weekly schedule, with a conflict check at `.../conflicts`.
- **Notices** — announcements with category (`EXAM`, `CLASS`, `EVENT`, `GENERAL`), pinned flag and expiry date. `GET /api/v1/notices` lists active notices only, pinned first; expired notices are hidden automatically.
- **Admin dashboard** — `GET /api/v1/admin/stats` returns totals for students, courses and enrolments, the average CGPA, the low-attendance count, enrolment counts per semester and the active notices.
- **API-key auth** — every `/api/**` route requires a valid `X-API-Key` header, compared in constant time. No sessions, no cookies.
- **RFC 7807 errors** — every error is a Problem Detail with `type`, `title`, `status`, `detail`, `instance`; validation errors list the offending fields.
- **Swagger UI** at `/swagger-ui.html`, health at `/actuator/health`.
- **React admin panel** — dashboard cards, student registration with CGPA view, course creation and enrolment, attendance marking and grading, timetable, notices (see `frontend/`).

## Architecture

```
controller/   REST endpoints (Student, Course, Enrolment, Attendance,
              Timetable, Notice, Admin) — thin, validation only
service/      business rules: enrolment caps, grades/CGPA, attendance
              percentages, timetable conflicts, admin statistics
repository/   Spring Data JPA — search, per-semester counts, active notices
model/        JPA entities: Student, Course, Enrolment, AttendanceRecord,
              TimetableSlot, Notice + GradeCalculator (pure grade logic)
filter/       API-key filter for /api/**
```

The backend never trusts the client for grades or dates: the letter grade is derived from marks on the server, attendance percentages are computed from stored records, and the credit-hour cap is checked against stored enrolments.

## Quick start

```bash
# Build and test (needs Java 17)
mvn test

# Run (H2 in-memory database)
mvn spring-boot:run
# or: java -jar target/student-portal-1.0.0.jar
```

The API listens on `http://localhost:8080`. The dev API key is
`portal-local-2026` — set `APP_API_KEY` to change it.

### With Docker and Postgres

```bash
docker compose up
# App on :8080, Postgres on :5432
```

### Frontend (React admin panel)

```bash
cd frontend
npm install
npm run dev
# Admin panel on http://localhost:5173 (proxies /api to the backend on :8080)
```

### Production

Use the `prod` profile with Postgres:

```bash
APP_API_KEY=<your-api-key>
DATABASE_URL=jdbc:postgresql://localhost:5432/student-portal
DATABASE_USER=student-portal
DATABASE_PASSWORD=<your-db-password>
SPRING_PROFILES_ACTIVE=prod
java -jar target/student-portal-1.0.0.jar
```

## API

All endpoints require `X-API-Key: portal-local-2026`

### Students

```bash
# Register a student
curl -X POST http://localhost:8080/api/v1/students \
  -H "X-API-Key: portal-local-2026" \
  -H "Content-Type: application/json" \
  -d '{"registrationNumber":"L1F26BSSE0030","fullName":"Taimoor","programme":"BS Software Engineering","semester":1,"email":"taimoor@example.com"}'

# Search (name, reg. no., programme) — paged
curl "http://localhost:8080/api/v1/students?q=taimoor&page=0&size=20" -H "X-API-Key: portal-local-2026"

# Get, update, change status, delete
curl http://localhost:8080/api/v1/students/1 -H "X-API-Key: portal-local-2026"
curl -X PATCH http://localhost:8080/api/v1/students/1/status \
  -H "X-API-Key: portal-local-2026" \
  -H "Content-Type: application/json" \
  -d '{"status":"SUSPENDED"}'
curl -X DELETE http://localhost:8080/api/v1/students/1 -H "X-API-Key: portal-local-2026"
```

### Courses

```bash
curl -X POST http://localhost:8080/api/v1/courses \
  -H "X-API-Key: portal-local-2026" \
  -H "Content-Type: application/json" \
  -d '{"code":"CP101","title":"Introduction to Computing","creditHours":3,"semester":1,"instructor":"Usman Akbar"}'

curl "http://localhost:8080/api/v1/courses?semester=1" -H "X-API-Key: portal-local-2026"
```

### Enrolments and grades

```bash
# Enrol student 1 in course 1 for semester 1 (max 18 credit hours per semester)
curl -X POST http://localhost:8080/api/v1/enrolments \
  -H "X-API-Key: portal-local-2026" \
  -H "Content-Type: application/json" \
  -d '{"studentId":1,"courseId":1,"semester":1}'

# Record marks — the letter grade is derived (88 -> A)
curl -X POST http://localhost:8080/api/v1/enrolments/1/grade \
  -H "X-API-Key: portal-local-2026" \
  -H "Content-Type: application/json" \
  -d '{"marks":88}'

# Full academic record: semester GPAs, CGPA, standing, transcript
curl http://localhost:8080/api/v1/enrolments/students/1/academic-record -H "X-API-Key: portal-local-2026"

# Drop an enrolment (frees its credit hours)
curl -X POST http://localhost:8080/api/v1/enrolments/1/drop -H "X-API-Key: portal-local-2026"
```

### Attendance

```bash
# Mark one session
curl -X POST http://localhost:8080/api/v1/attendance \
  -H "X-API-Key: portal-local-2026" \
  -H "Content-Type: application/json" \
  -d '{"enrolmentId":1,"sessionDate":"2026-12-21","status":"PRESENT"}'

# Attendance percentage for one enrolment
curl http://localhost:8080/api/v1/attendance/enrolments/1/summary -H "X-API-Key: portal-local-2026"

# Everyone below 75% attendance
curl http://localhost:8080/api/v1/attendance/low -H "X-API-Key: portal-local-2026"
```

### Timetable

```bash
# Add a Monday 09:00-10:00 class in Room A
curl -X POST http://localhost:8080/api/v1/timetable \
  -H "X-API-Key: portal-local-2026" \
  -H "Content-Type: application/json" \
  -d '{"courseId":1,"dayOfWeek":"MONDAY","startTime":"09:00","endTime":"10:00","room":"Room A","semester":1}'

# Weekly schedule for semester 1, and one student's own schedule
curl "http://localhost:8080/api/v1/timetable?semester=1" -H "X-API-Key: portal-local-2026"
curl "http://localhost:8080/api/v1/timetable/students/1?semester=1" -H "X-API-Key: portal-local-2026"
```

### Notices

```bash
curl -X POST http://localhost:8080/api/v1/notices \
  -H "X-API-Key: portal-local-2026" \
  -H "Content-Type: application/json" \
  -d '{"title":"Midterm dates","body":"Midterms start 25 Jan.","category":"EXAM","pinned":true,"expiresAt":"2027-01-31"}'

# Active notices only (expired ones are hidden)
curl http://localhost:8080/api/v1/notices -H "X-API-Key: portal-local-2026"
```

### Admin

```bash
curl http://localhost:8080/api/v1/admin/stats -H "X-API-Key: portal-local-2026"
curl http://localhost:8080/api/v1/admin/low-attendance -H "X-API-Key: portal-local-2026"
```

## Configuration

| Setting | Env var | Default |
|---|---|---|
| API key | `APP_API_KEY` | `portal-local-2026` (dev only) |
| Max credit hours / semester | `PORTAL_MAX_CREDITS` | `18` |
| Low-attendance threshold % | `PORTAL_LOW_ATTENDANCE` | `75` |
| Database URL (prod) | `DATABASE_URL` | `jdbc:postgresql://localhost:5432/student-portal` |

## Screenshots

<!-- Add screenshots of the admin panel here after running the frontend. -->

## License

MIT — see [LICENSE](LICENSE).
