-- Test-only academic catalog fixture.
-- Uses negative IDs to avoid colliding with normal BIGSERIAL production/dev data.

-- Clean up previous test fixture data first, in reverse foreign-key order.

DELETE FROM assessment_events
WHERE id IN (-8001, -8002, -8003);

DELETE FROM curriculum_subjects
WHERE id IN (-7001, -7002, -7003);

DELETE FROM requirement_groups
WHERE id IN (-5001, -5002, -5003);

DELETE FROM subjects
WHERE id IN (-6001, -6002, -6003);

DELETE FROM curricula
WHERE id IN (-4001);

DELETE FROM programs
WHERE id IN (-3001);

DELETE FROM departments
WHERE id IN (-2001, -2002);

DELETE FROM faculties
WHERE id IN (-1001);

DELETE FROM universities
WHERE id IN (-1);


-- University

INSERT INTO universities (
    id,
    name,
    short_name
) VALUES (
             -1,
             'Test University',
             'TSTU'
         );


-- Faculty

INSERT INTO faculties (
    id,
    university_id,
    name,
    short_name
) VALUES (
             -1001,
             -1,
             'Test Faculty of Engineering',
             'TSTENG'
         );


-- Departments

INSERT INTO departments (
    id,
    faculty_id,
    name,
    short_name
) VALUES
      (
          -2001,
          -1001,
          'Test Department of Software Engineering',
          'TSTSOFT'
      ),
      (
          -2002,
          -1001,
          'Test Department of Mathematics',
          'TSTMATH'
      );


-- Study program

INSERT INTO programs (
    id,
    faculty_id,
    name,
    level,
    language
) VALUES (
             -3001,
             -1001,
             'Test Computer Engineering',
             'BSC',
             'HU'
         );


-- Curriculum

INSERT INTO curricula (
    id,
    program_id,
    name,
    valid_from_year,
    total_semesters,
    source_url
) VALUES (
             -4001,
             -3001,
             'Test Curriculum 2026',
             2026,
             7,
             'https://example.com/test-curriculum'
         );


-- Requirement groups

INSERT INTO requirement_groups (
    id,
    curriculum_id,
    name,
    type,
    min_credits,
    min_subjects,
    max_subjects
) VALUES
      (
          -5001,
          -4001,
          'Test Mandatory Core Subjects',
          'MANDATORY_CORE',
          NULL,
          NULL,
          NULL
      ),
      (
          -5002,
          -4001,
          'Test Professional Required Electives',
          'PROFESSIONAL_REQUIRED_ELECTIVE',
          5,
          1,
          NULL
      ),
      (
          -5003,
          -4001,
          'Test Financial and Social Mandatory Subjects',
          'FINANCIAL_AND_SOCIAL_MANDATORY',
          2,
          1,
          NULL
      );


-- Subjects
-- Important: your V2 subjects table does NOT have source_url.

INSERT INTO subjects (
    id,
    code,
    name,
    credits,
    offering_department_id
) VALUES
      (
          -6001,
          'TEST101',
          'Test Databases',
          5,
          -2001
      ),
      (
          -6002,
          'TEST102',
          'Test Software Engineering',
          5,
          -2001
      ),
      (
          -6003,
          'TEST201',
          'Test Economics',
          2,
          -2002
      );


-- Curriculum-subject connections

INSERT INTO curriculum_subjects (
    id,
    curriculum_id,
    subject_id,
    requirement_group_id,
    recommended_semester,
    is_mandatory,
    typical_semester
) VALUES
      (
          -7001,
          -4001,
          -6001,
          -5001,
          3,
          TRUE,
          'AUTUMN'
      ),
      (
          -7002,
          -4001,
          -6002,
          -5002,
          4,
          FALSE,
          'SPRING'
      ),
      (
          -7003,
          -4001,
          -6003,
          -5003,
          2,
          TRUE,
          'BOTH'
      );


-- Assessment events

INSERT INTO assessment_events (
    id,
    subject_id,
    event_type,
    starts_at,
    ends_at,
    location,
    source_url,
    is_optional,
    default_included
) VALUES
      (
          -8001,
          -6001,
          'MIDTERM',
          '2026-10-15 10:00:00',
          '2026-10-15 12:00:00',
          'Test Building A, Room 101',
          'https://example.com/test-assessments/test101-midterm',
          FALSE,
          TRUE
      ),
      (
          -8002,
          -6001,
          'MIDTERM_RETAKE',
          '2026-11-12 10:00:00',
          '2026-11-12 12:00:00',
          'Test Building A, Room 101',
          'https://example.com/test-assessments/test101-retake',
          TRUE,
          FALSE
      ),
      (
          -8003,
          -6002,
          'FINAL_EXAM',
          '2026-12-18 09:00:00',
          '2026-12-18 11:00:00',
          'Test Building B, Room 202',
          'https://example.com/test-assessments/test102-final',
          FALSE,
          TRUE
      );