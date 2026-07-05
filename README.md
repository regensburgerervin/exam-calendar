# Exam Calendar

Exam Calendar is a full-stack web application for helping university students collect academic assessment dates and later export them to calendar formats.

The main goal is not just to display a calendar. The goal is to help students find the correct subjects based on their university, faculty, study program, and curriculum, then collect the related assessment events such as exams, midterms, retakes, second retakes, and deadlines.

The first target institution is BME VIK.

---

## Project Status

This project is currently under active development.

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
- Backend integration tests for the academic catalog endpoints
- Frontend academic selection flow
- Subject selection from curriculum groups
- Assessment event preview for selected subjects
- Event type filtering on the frontend
- Basic frontend component refactor for the academic selection flow

Not implemented yet:

- `.ics` calendar export
- Google Calendar integration
- Real scraping/import pipeline
- User accounts
- Production deployment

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

Example flow:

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

The backend has integration tests for the academic catalog API.

The tests currently require:

- A running PostgreSQL container
- The required database environment variables
- The Spring `test` profile

The main integration test class is:

    backend/src/test/java/hu/regensburger/examcalendar/catalog/AcademicCatalogEndpointIntegrationTest.java

The tests use fixture data from:

    backend/src/test/resources/test-data/academic-catalog-test-data.sql

The fixture uses negative IDs so it does not collide with normal development seed data.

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

## Database Migrations

Database schema changes are managed with Flyway.

Current migration responsibilities include:

- Creating the legacy `exams` table
- Creating the academic catalog schema
- Seeding sample academic catalog data
- Aligning enum values used by the database and Java code

Hibernate is configured to validate the schema instead of creating or changing it automatically.

---

## Current Development Roadmap

### Completed

- Phase 0: project planning and architecture direction
- Phase 1: full-stack skeleton and backend/frontend connection
- Phase 2: persistent exam CRUD prototype with PostgreSQL, JPA, validation, and Flyway
- Phase 3: academic catalog backend and frontend academic selection flow

### Next

- Phase 4: calendar export MVP

### Later

- Scraping/import pipeline
- Google Calendar integration
- User accounts
- Deployment
- Testcontainers-based backend tests

---

## About

A web app for collecting university assessment dates and exporting them to calendar formats.