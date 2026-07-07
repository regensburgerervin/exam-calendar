# Exam Calendar

Exam Calendar is a full-stack web application for helping university students find relevant academic assessment dates and export them to calendar formats.

The main goal is not only to display dates in a calendar view. The goal is to help students select the correct academic context — university, faculty, study program, curriculum, semester, and subjects — then collect the related assessment events such as exams, midterms, retakes, second retakes, and assignment deadlines.

The first target institution is BME VIK.

---

## Project Status

This project is currently under active development.

The current MVP flow is implemented:

- Academic catalog browsing
- University, faculty, program, and curriculum selection
- Curriculum subject browsing
- Subject filtering by requirement group and semester
- Subject selection
- Assessment event preview for selected subjects
- Assessment event filtering by event type
- `.ics` calendar export for the currently visible assessment events

Completed so far:

- Full-stack project setup
- React TypeScript frontend
- Spring Boot backend
- PostgreSQL database with Docker Compose
- Flyway database migrations
- Legacy exam CRUD prototype
- Academic catalog database model
- Academic catalog seed data
- Read-only academic catalog API
- Assessment event API
- `.ics` calendar export API
- Frontend `.ics` export button
- Backend tests for calendar generation logic
- Backend integration tests for academic catalog endpoints
- Frontend academic selection flow
- Basic frontend component refactor for the academic selection flow

Not implemented yet:

- Google Calendar API integration
- Real scraping/import pipeline
- User accounts
- Production deployment
- Advanced UI/UX polish
- Testcontainers-based backend test setup

---

## Current User Flow

The current frontend supports this academic selection flow:

1. Select a university.
2. Select a faculty.
3. Select a study program.
4. Select a curriculum.
5. Filter curriculum subjects by requirement group and semester.
6. Select subjects.
7. Preview assessment events for the selected subjects.
8. Filter assessment events by event type.
9. Export the currently visible assessment events as an `.ics` calendar file.

This is the first version of the main product flow. It replaces the earlier manual exam-entry prototype as the main direction of the project.

---

## Tech Stack

### Backend

- Java 21
- Spring Boot
- Spring Web MVC
- Spring Data JPA
- Hibernate
- Bean Validation
- Flyway
- PostgreSQL
- biweekly for iCalendar / `.ics` generation

### Frontend

- React
- TypeScript
- Vite
- CSS

### Development Tools

- Docker Compose
- Git
- GitHub
- IntelliJ IDEA recommended for backend development

---

## Main Domain Model

The current backend is centered around academic catalog data.

Main concepts:

    University
    Faculty
    Department
    StudyProgram
    Curriculum
    RequirementGroup
    Subject
    CurriculumSubject
    AssessmentEvent

The earlier `Exam` model still exists as a legacy prototype from the first backend phase, but the main project direction is now based on `Subject` and `AssessmentEvent`.

---

## Project Structure

    exam-calendar/
    ├── backend/                 # Spring Boot backend
    ├── frontend/                # React TypeScript frontend
    ├── docs/                    # Project documentation and planning notes
    ├── docker-compose.yml       # Local PostgreSQL setup
    ├── .env.example             # Example environment variables
    └── README.md

---

## Current API Overview

The backend currently supports this academic catalog flow:

    GET /api/universities
    GET /api/faculties?universityId={universityId}
    GET /api/departments?facultyId={facultyId}
    GET /api/programs?facultyId={facultyId}
    GET /api/curricula?programId={programId}
    GET /api/curricula/{curriculumId}/subjects
    GET /api/assessment-events?subjectIds={subjectId1}&subjectIds={subjectId2}
    POST /api/calendar-export/ics

Example academic selection flow:

1. Get universities.
2. Select a university.
3. Get faculties for that university.
4. Select a faculty.
5. Get study programs for that faculty.
6. Select a study program.
7. Get curricula for that program.
8. Select a curriculum.
9. Get grouped subjects for that curriculum.
10. Select subjects.
11. Get assessment events for the selected subjects.
12. Filter assessment events by event type.
13. Export the visible assessment events as an `.ics` file.

### Calendar Export Endpoint

The `.ics` export endpoint accepts selected assessment event IDs and returns a downloadable calendar file.

Request:

    POST /api/calendar-export/ics
    Content-Type: application/json
    Accept: text/calendar

    {
      "assessmentEventIds": [1, 2, 3],
      "calendarName": "Exam Calendar"
    }

Response:

    Content-Type: text/calendar; charset=UTF-8
    Content-Disposition: attachment; filename="exam-calendar.ics"

The exported file can be imported into calendar applications that support the iCalendar format, such as Google Calendar, Apple Calendar, and Outlook.

---

## Requirements

Before running the project locally, install:

- Java 21
- Node.js
- Docker Desktop
- Git
- An IDE such as IntelliJ IDEA

Optional:

- Maven, if you want to run backend commands from the terminal instead of using the IDE

---

## Environment Variables

The backend uses environment variables for database configuration.

Typical local values:

    POSTGRES_PORT=5432
    POSTGRES_DB=exam_calendar
    POSTGRES_USER=exam_calendar_user
    POSTGRES_PASSWORD=<your-local-password>

Do not commit real passwords.

Use `.env.example` as a reference for local setup.

The frontend uses a Vite environment variable for the backend base URL:

    VITE_API_BASE_URL=http://localhost:8080

---

## Running the Database

Start PostgreSQL with Docker Compose from the project root:

    docker compose up -d

Stop the database:

    docker compose down

If you need to reset local development data completely, stop the database and remove the Docker volume. Be careful because this deletes local data.

---

## Running the Backend

The recommended way during development is to run the backend from IntelliJ IDEA.

Steps:

1. Open the `backend/` project in IntelliJ.
2. Make sure the PostgreSQL container is running.
3. Configure the backend run configuration with the required environment variables.
4. Run the Spring Boot application.

The backend runs locally on:

    http://localhost:8080

Health check:

    GET http://localhost:8080/api/health

---

## Running the Frontend

Open a terminal in the `frontend/` folder:

    npm install
    npm run dev

The Vite development server will print the local frontend URL in the terminal.

Before running the frontend, make sure the backend is running and `VITE_API_BASE_URL` points to the backend.

---

## Running Backend Tests

The backend contains tests for the academic catalog flow and calendar export logic.

Some backend integration tests require:

- A running PostgreSQL container
- The required database environment variables
- The Spring `test` profile or equivalent test run configuration

Important test areas:

    backend/src/test/java/hu/regensburger/examcalendar/catalog/
    backend/src/test/java/hu/regensburger/examcalendar/calendar/

The test fixture data is stored under:

    backend/src/test/resources/test-data/

The academic catalog fixture uses negative IDs so it does not collide with normal development seed data.

### Running Tests from IntelliJ

1. Start PostgreSQL with Docker Compose.
2. Open the test class.
3. Add the required environment variables to the JUnit run configuration.
4. Run the test class.

### Running Tests from Terminal

If Maven is available, set the required environment variables first.

PowerShell example:

    $env:POSTGRES_PORT="5432"
    $env:POSTGRES_DB="exam_calendar"
    $env:POSTGRES_USER="exam_calendar_user"
    $env:POSTGRES_PASSWORD="<your-local-password>"

Then run:

    mvn test

---

## Running Frontend Checks

Open a terminal in the `frontend/` folder:

    npm run build

This checks that the TypeScript frontend compiles successfully.

---

## Database Migrations

Database schema changes are managed with Flyway.

Current migration responsibilities include:

- Creating the legacy `exams` table
- Creating the academic catalog schema
- Seeding sample academic catalog data
- Aligning enum values used by the database and Java code

Hibernate is configured to validate the schema instead of creating or changing it automatically.

---

## Calendar Export Design

Calendar export is implemented as a simple `.ics` file download.

Current design:

- The frontend collects the IDs of the currently visible assessment events.
- The frontend sends those IDs to the backend.
- The backend loads the matching `AssessmentEvent` records.
- The backend maps them into calendar export items.
- The backend generates an iCalendar file.
- The frontend downloads the file as `exam-calendar.ics`.

Google Calendar API integration is intentionally deferred. The `.ics` approach keeps the MVP simple while still providing a useful calendar export feature.

---

## Current Development Roadmap

### Completed

- Phase 0: project planning and architecture direction
- Phase 1: full-stack skeleton and backend/frontend connection
- Phase 2: persistent exam CRUD prototype with PostgreSQL, JPA, validation, and Flyway
- Phase 3: academic catalog backend and frontend academic selection flow
- Phase 4: `.ics` calendar export MVP

### Next

- Improve frontend layout and visual polish
- Improve calendar export error handling
- Add stronger integration test setup for export endpoints
- Prepare the project for portfolio/CV presentation

### Later

- Scraping/import pipeline
- Google Calendar integration
- User accounts
- Production deployment
- Testcontainers-based backend tests

---

## About

Exam Calendar is a full-stack portfolio project for collecting university assessment dates and exporting them to calendar formats.