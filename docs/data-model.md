# Data Model

This document describes the current backend data model of the Exam Calendar project.

The project originally started with a simple `Exam` CRUD prototype. The main model has now moved toward an academic catalog structure based on universities, faculties, programs, curricula, subjects, and assessment events.

The current main domain is subject-centered:

```text
University
→ Faculty
→ Study Program
→ Curriculum
→ Curriculum Subject
→ Subject
→ Assessment Event
```

---

## Current Status

The academic catalog backend model is implemented.

The current model supports:

- universities
- faculties
- departments
- study programs
- curricula
- subjects
- curriculum requirement groups
- subject placement inside curricula
- assessment events for subjects

The old `Exam` model still exists as a legacy prototype from Phase 2, but it is no longer the main direction of the project.

---

## Main Domain Concepts

### University

Represents a university.

Example:

```text
Budapesti Műszaki és Gazdaságtudományi Egyetem
BME
```

A university can have multiple faculties.

---

### Faculty

Represents a faculty inside a university.

Example:

```text
Villamosmérnöki és Informatikai Kar
VIK
```

A faculty belongs to one university.

A faculty can have:

- departments
- study programs

---

### Department

Represents an academic department inside a faculty.

Example:

```text
Távközlési és Mesterséges Intelligencia Tanszék
TMIT
```

A department belongs to one faculty.

A department can offer multiple subjects.

---

### StudyProgram

Represents a university study program.

Example:

```text
Mérnökinformatikus BSc, Hungarian language
```

A study program belongs to one faculty.

The database table is called:

```text
programs
```

The Java entity is called:

```text
StudyProgram
```

This naming avoids conflict with the common programming word `Program`.

---

### Curriculum

Represents a curriculum version for a study program.

Example:

```text
2022-től felvetteknek
```

A curriculum belongs to one study program.

A study program can have multiple curricula over time.

---

### RequirementGroup

Represents a subject group inside a curriculum.

Examples:

```text
Kötelező törzsanyag
Kötelezően választható szakmai tárgyak
Gazdasági és humán kötelező tárgyak
Szabadon választható tárgyak
```

Requirement groups help organize subjects in a way that matches university curriculum structure.

---

### Subject

Represents a university subject.

Example:

```text
VITMAB04 — Adatbázisok
```

A subject is offered by one department.

A subject can appear in one or more curricula through `CurriculumSubject`.

---

### CurriculumSubject

Represents the connection between a curriculum and a subject.

This is not just a simple many-to-many connection. It also stores curriculum-specific information, such as:

- requirement group
- recommended semester
- mandatory status
- typical semester

This makes it possible for the same subject to appear differently in different curricula later.

---

### AssessmentEvent

Represents an academic event related to a subject.

Examples:

```text
midterm
retake midterm
second retake
final exam
assignment deadline
signature retake
```

An assessment event belongs to one subject.

The project uses `AssessmentEvent` instead of `Exam` because the system needs to represent more than final exams.

---

## Relationship Overview

```text
University 1 ── * Faculty

Faculty 1 ── * Department
Faculty 1 ── * StudyProgram

StudyProgram 1 ── * Curriculum

Curriculum 1 ── * RequirementGroup
Curriculum 1 ── * CurriculumSubject

Department 1 ── * Subject

Subject 1 ── * CurriculumSubject
Subject 1 ── * AssessmentEvent

RequirementGroup 1 ── * CurriculumSubject
```

---

## Database Tables

The current academic catalog schema contains these tables:

```text
universities
faculties
departments
programs
curricula
subjects
requirement_groups
curriculum_subjects
assessment_events
```

The legacy prototype table still exists:

```text
exams
```

---

## Table: universities

Stores universities.

| Column | Type | Notes |
|---|---|---|
| `id` | `BIGSERIAL` | Primary key |
| `name` | `VARCHAR(255)` | Required |
| `short_name` | `VARCHAR(255)` | Required, unique |

### Constraints

| Constraint | Purpose |
|---|---|
| Primary key on `id` | Identifies each university |
| Unique `short_name` | Prevents duplicate university short names |

---

## Table: faculties

Stores faculties that belong to universities.

| Column | Type | Notes |
|---|---|---|
| `id` | `BIGSERIAL` | Primary key |
| `university_id` | `BIGINT` | Required foreign key to `universities.id` |
| `name` | `VARCHAR(255)` | Required |
| `short_name` | `VARCHAR(255)` | Required |

### Constraints

| Constraint | Purpose |
|---|---|
| Primary key on `id` | Identifies each faculty |
| Foreign key `university_id` | Connects faculty to university |
| Unique `(university_id, short_name)` | Prevents duplicate faculty short names inside the same university |

---

## Table: departments

Stores departments that belong to faculties.

| Column | Type | Notes |
|---|---|---|
| `id` | `BIGSERIAL` | Primary key |
| `faculty_id` | `BIGINT` | Required foreign key to `faculties.id` |
| `name` | `VARCHAR(255)` | Required |
| `short_name` | `VARCHAR(255)` | Required |

### Constraints

| Constraint | Purpose |
|---|---|
| Primary key on `id` | Identifies each department |
| Foreign key `faculty_id` | Connects department to faculty |
| Unique `(faculty_id, short_name)` | Prevents duplicate department short names inside the same faculty |

---

## Table: programs

Stores study programs.

The Java entity name is `StudyProgram`.

| Column | Type | Notes |
|---|---|---|
| `id` | `BIGSERIAL` | Primary key |
| `faculty_id` | `BIGINT` | Required foreign key to `faculties.id` |
| `name` | `VARCHAR(255)` | Required |
| `level` | `VARCHAR(255)` | Required enum string |
| `language` | `VARCHAR(255)` | Required enum string |

### Constraints

| Constraint | Purpose |
|---|---|
| Primary key on `id` | Identifies each study program |
| Foreign key `faculty_id` | Connects program to faculty |
| Unique `(faculty_id, name, level, language)` | Prevents duplicate study programs in the same faculty |

---

## Table: curricula

Stores curriculum versions for study programs.

| Column | Type | Notes |
|---|---|---|
| `id` | `BIGSERIAL` | Primary key |
| `program_id` | `BIGINT` | Required foreign key to `programs.id` |
| `name` | `VARCHAR(255)` | Required |
| `valid_from_year` | `INT` | Required, must be greater than 1900 |
| `total_semesters` | `INT` | Required, must be greater than 0 |
| `source_url` | `VARCHAR(2048)` | Optional |

### Constraints

| Constraint | Purpose |
|---|---|
| Primary key on `id` | Identifies each curriculum |
| Foreign key `program_id` | Connects curriculum to study program |
| Unique `(program_id, valid_from_year)` | Prevents duplicate curriculum versions for the same program and year |
| Check `valid_from_year > 1900` | Prevents invalid years |
| Check `total_semesters > 0` | Prevents invalid curriculum length |

---

## Table: subjects

Stores subjects.

| Column | Type | Notes |
|---|---|---|
| `id` | `BIGSERIAL` | Primary key |
| `code` | `VARCHAR(255)` | Required, unique |
| `name` | `VARCHAR(255)` | Required |
| `credits` | `INT` | Required, must be greater than or equal to 0 |
| `offering_department_id` | `BIGINT` | Required foreign key to `departments.id` |

### Constraints

| Constraint | Purpose |
|---|---|
| Primary key on `id` | Identifies each subject |
| Unique `code` | Prevents duplicate subject codes |
| Foreign key `offering_department_id` | Connects subject to offering department |
| Check `credits >= 0` | Prevents invalid credit values |

### Note

The `subjects` table currently does not have a `source_url` column.

If source tracking is needed for individual subjects later, it should be added with a new Flyway migration.

---

## Table: requirement_groups

Stores curriculum requirement groups.

| Column | Type | Notes |
|---|---|---|
| `id` | `BIGSERIAL` | Primary key |
| `curriculum_id` | `BIGINT` | Required foreign key to `curricula.id` |
| `name` | `VARCHAR(255)` | Required |
| `type` | `VARCHAR(255)` | Required enum string |
| `min_credits` | `INT` | Optional, must be null or greater than or equal to 0 |
| `min_subjects` | `INT` | Optional, must be null or greater than or equal to 0 |
| `max_subjects` | `INT` | Optional, must be null or greater than or equal to 0 |

### Constraints

| Constraint | Purpose |
|---|---|
| Primary key on `id` | Identifies each requirement group |
| Foreign key `curriculum_id` | Connects requirement group to curriculum |
| Unique `(curriculum_id, type)` | Prevents duplicate requirement group types inside the same curriculum |
| Check `min_credits IS NULL OR min_credits >= 0` | Prevents invalid minimum credits |
| Check `min_subjects IS NULL OR min_subjects >= 0` | Prevents invalid minimum subject count |
| Check `max_subjects IS NULL OR max_subjects >= 0` | Prevents invalid maximum subject count |

---

## Table: curriculum_subjects

Stores subject placement inside a curriculum.

This table connects:

```text
Curriculum
Subject
RequirementGroup
```

It also stores curriculum-specific subject metadata.

| Column | Type | Notes |
|---|---|---|
| `id` | `BIGSERIAL` | Primary key |
| `curriculum_id` | `BIGINT` | Required foreign key to `curricula.id` |
| `subject_id` | `BIGINT` | Required foreign key to `subjects.id` |
| `requirement_group_id` | `BIGINT` | Required foreign key to `requirement_groups.id` |
| `recommended_semester` | `INT` | Optional, must be null or greater than 0 |
| `is_mandatory` | `BOOLEAN` | Required |
| `typical_semester` | `VARCHAR(255)` | Optional enum string |

### Constraints

| Constraint | Purpose |
|---|---|
| Primary key on `id` | Identifies each curriculum-subject connection |
| Foreign key `curriculum_id` | Connects row to curriculum |
| Foreign key `subject_id` | Connects row to subject |
| Foreign key `requirement_group_id` | Connects row to requirement group |
| Unique `(curriculum_id, subject_id)` | Prevents the same subject from appearing twice in the same curriculum |
| Check `recommended_semester IS NULL OR recommended_semester > 0` | Prevents invalid semester values |

---

## Table: assessment_events

Stores academic events related to subjects.

| Column | Type | Notes |
|---|---|---|
| `id` | `BIGSERIAL` | Primary key |
| `subject_id` | `BIGINT` | Required foreign key to `subjects.id` |
| `event_type` | `VARCHAR(255)` | Required enum string |
| `starts_at` | `TIMESTAMP` | Required |
| `ends_at` | `TIMESTAMP` | Optional |
| `location` | `VARCHAR(255)` | Optional |
| `source_url` | `VARCHAR(2048)` | Optional |
| `is_optional` | `BOOLEAN` | Required |
| `default_included` | `BOOLEAN` | Required |

### Constraints

| Constraint | Purpose |
|---|---|
| Primary key on `id` | Identifies each assessment event |
| Foreign key `subject_id` | Connects assessment event to subject |
| Check `ends_at IS NULL OR ends_at > starts_at` | Prevents invalid event time ranges |

---

## Java Entities

The main Java entities are:

```text
University
Faculty
Department
StudyProgram
Curriculum
RequirementGroup
Subject
CurriculumSubject
AssessmentEvent
```

---

## Entity Relationship Style

Most relationships are modeled as child-to-parent `@ManyToOne` relationships.

Examples:

```text
Faculty -> University
Department -> Faculty
StudyProgram -> Faculty
Curriculum -> StudyProgram
RequirementGroup -> Curriculum
Subject -> Department
CurriculumSubject -> Curriculum
CurriculumSubject -> Subject
CurriculumSubject -> RequirementGroup
AssessmentEvent -> Subject
```

Parent-side `@OneToMany` collections are intentionally avoided for now.

Reasons:

- simpler entity model
- fewer circular reference issues
- less risk of accidental large object graphs
- less JSON serialization trouble
- easier DTO mapping
- easier learning path

Parent-side collections can be added later if there is a clear use case.

---

## Enums

The project stores enums as strings in the database.

The Java mapping uses:

```java
@Enumerated(EnumType.STRING)
```

This means database values must match Java enum constants exactly.

---

## ProgramLevel

Used by `StudyProgram`.

Current values:

```text
BSC
MSC
PHD
OTHER
```

---

## ProgramLanguage

Used by `StudyProgram`.

Current values:

```text
HU
EN
```

---

## RequirementGroupType

Used by `RequirementGroup`.

Current values:

```text
MANDATORY_CORE
PROFESSIONAL_REQUIRED_ELECTIVE
FINANCIAL_AND_SOCIAL_MANDATORY
FINANCIAL_AND_SOCIAL_ELECTIVE
FREE_ELECTIVE
CRITERION
SPECIALIZATION
```

---

## TypicalSemester

Used by `CurriculumSubject`.

Current values:

```text
AUTUMN
SPRING
BOTH
UNKNOWN
```

---

## AssessmentEventType

Used by `AssessmentEvent`.

Current values:

```text
FINAL_EXAM
MIDTERM
MIDTERM_RETAKE
MIDTERM_SECOND_RETAKE
ASSIGNMENT_DEADLINE
SIGNATURE_RETAKE
OTHER
```

---

## Machine Values and Display Values

The codebase uses English machine-readable enum values.

Example:

```text
FINANCIAL_AND_SOCIAL_MANDATORY
```

User-facing display values may be Hungarian.

Example:

```text
Gazdasági és humán kötelező tárgyak
```

This keeps the backend consistent while still supporting real university terminology.

---

## Important Naming Choices

### StudyProgram vs programs

The database table is called:

```text
programs
```

The Java entity is called:

```text
StudyProgram
```

The API uses:

```text
programId
```

This gives a clean public API while avoiding an overly generic Java class name.

---

### AssessmentEvent vs Exam

The project uses:

```text
AssessmentEvent
```

instead of:

```text
Exam
```

because the system needs to represent many types of academic events, not only final exams.

---

### CurriculumSubject Instead of Direct Many-to-Many

The relationship between curricula and subjects is modeled with an explicit join entity:

```text
CurriculumSubject
```

This is better than a direct many-to-many relationship because the connection has its own data:

- requirement group
- recommended semester
- mandatory status
- typical semester

---

## Current API Response Strategy

The backend returns DTOs instead of returning JPA entities directly.

DTO responses usually include:

```text
own ID
parent ID
parent short display field
own display fields
```

Example subject item response fields:

```text
curriculumSubjectId
curriculumId
subjectId
subjectCode
subjectName
credits
offeringDepartmentId
offeringDepartmentShortName
offeringFacultyId
offeringFacultyShortName
offeringUniversityId
offeringUniversityShortName
recommendedSemester
mandatory
typicalSemester
```

This keeps the frontend simple because it does not need to perform extra lookup requests for common labels.

---

## Current Endpoint Flow Supported by the Model

The model supports this backend API flow:

```text
GET /api/universities
GET /api/faculties?universityId=...
GET /api/departments?facultyId=...
GET /api/programs?facultyId=...
GET /api/curricula?programId=...
GET /api/curricula/{curriculumId}/subjects
GET /api/assessment-events?subjectIds=...
```

This matches the planned frontend flow:

```text
select university
→ select faculty
→ select study program
→ select curriculum
→ select subjects
→ view assessment events
```

---

## Legacy Exam Model

The legacy `Exam` model and `exams` table still exist from Phase 2.

They were useful for learning:

- basic CRUD
- validation
- Spring Data JPA
- PostgreSQL persistence
- Flyway migrations

However, they are not the main long-term domain model.

The long-term model should be based on:

```text
Subject
AssessmentEvent
```

The legacy exam prototype may be removed later after the new academic catalog flow fully replaces it.

---

## Test Data Model

Integration tests use a separate test-owned SQL fixture:

```text
src/test/resources/test-data/academic-catalog-test-data.sql
```

The fixture uses negative IDs, such as:

```text
-1
-1001
-3001
-4001
-6001
```

This avoids collisions with normal positive `BIGSERIAL` IDs.

It also means tests do not depend on normal development seed data.

---

## Future Model Extensions

Possible future additions:

### AcademicTerm

A formal academic term model may be added later.

Possible fields:

```text
id
academic_year
season
starts_at
ends_at
```

This was deferred because the MVP can work with current/sample semester data and date ranges.

---

### User

If user accounts are added later, a `users` table may be introduced.

Possible use cases:

- saving selected subjects
- saving preferred university/faculty/program/curriculum
- Google Calendar integration ownership
- personal calendar exports

---

### UserSubjectSelection

If users can save subject selections, a table like this may be added:

```text
user_subject_selections
```

Possible fields:

```text
id
user_id
curriculum_subject_id
created_at
```

---

### ImportSource

If scraping/import becomes more advanced, an import source model may be added.

Possible use cases:

- track where data came from
- track import timestamps
- track import status
- detect changed source data

---

### CalendarExport

If exports need to be tracked, a calendar export model may be added.

Possible use cases:

- remember generated exports
- prevent duplicate Google Calendar events
- track user export history

---

## Current Model Limitations

The current model is intentionally not final.

Known limitations:

- no formal academic term table yet
- no user accounts
- no saved subject selections
- no scraper/import tracking table
- no event deduplication strategy yet
- no Google Calendar event mapping yet
- legacy `exams` table still exists
- `subjects` do not currently store individual `source_url`

These limitations are acceptable for the current phase.

---

## Summary

The project has moved from a simple exam CRUD model to a more realistic academic catalog model.

The current model supports the main MVP flow:

```text
academic context selection
→ subject selection
→ assessment event listing
```

This provides a strong backend foundation for the next phase: building the frontend academic selection flow.
