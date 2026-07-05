CREATE TABLE universities (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    short_name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE faculties (
    id BIGSERIAL PRIMARY KEY,
    university_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    short_name VARCHAR(255) NOT NULL,

    CONSTRAINT fk_faculties_university
    FOREIGN KEY (university_id)
    REFERENCES universities(id),

    CONSTRAINT uk_faculties_university_id_short_name
    UNIQUE (university_id, short_name)
);

CREATE TABLE departments (
    id BIGSERIAL PRIMARY KEY,
    faculty_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    short_name VARCHAR(255) NOT NULL,

    CONSTRAINT fk_departments_faculty
    FOREIGN KEY (faculty_id)
    REFERENCES faculties(id),

    CONSTRAINT uk_departments_faculty_id_short_name
    UNIQUE (faculty_id, short_name)
);

CREATE TABLE programs (
    id BIGSERIAL PRIMARY KEY,
    faculty_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    level VARCHAR(255) NOT NULL,
    language VARCHAR(255) NOT NULL,

    CONSTRAINT fk_programs_faculty
    FOREIGN KEY (faculty_id)
    REFERENCES faculties(id),

    CONSTRAINT uk_programs_faculty_id_name_level_language
    UNIQUE (faculty_id, name, level, language)
);

CREATE TABLE curricula (
    id BIGSERIAL PRIMARY KEY,
    program_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    valid_from_year INT NOT NULL CHECK (valid_from_year > 1900),
    total_semesters INT NOT NULL CHECK (total_semesters > 0),
    source_url VARCHAR(2048),

    CONSTRAINT fk_curricula_program
    FOREIGN KEY (program_id)
    REFERENCES programs(id),

    CONSTRAINT uk_curricula_program_id_valid_from_year
    UNIQUE (program_id, valid_from_year)
);

CREATE TABLE subjects (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    credits INT NOT NULL CHECK (credits >= 0),
    offering_department_id BIGINT NOT NULL,

    CONSTRAINT fk_subjects_department
    FOREIGN KEY (offering_department_id)
    REFERENCES departments(id)

);

CREATE TABLE requirement_groups (
    id BIGSERIAL PRIMARY KEY,
    curriculum_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(255) NOT NULL,
    min_credits INT CHECK (min_credits IS NULL OR min_credits >= 0),
    min_subjects INT CHECK (min_subjects IS NULL OR min_subjects >= 0),
    max_subjects INT CHECK (max_subjects IS NULL OR max_subjects >= 0),

    CONSTRAINT fk_requirement_groups_curriculum
    FOREIGN KEY (curriculum_id)
    REFERENCES curricula(id),

    CONSTRAINT uk_requirement_groups_curriculum_id_type
    UNIQUE(curriculum_id, type)
);

CREATE TABLE curriculum_subjects (
    id BIGSERIAL PRIMARY KEY,
    curriculum_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    requirement_group_id BIGINT NOT NULL,
    recommended_semester INT CHECK (recommended_semester IS NULL OR recommended_semester > 0),
    is_mandatory BOOLEAN NOT NULL,
    typical_semester VARCHAR(255),

    CONSTRAINT fk_curriculum_subjects_curriculum
    FOREIGN KEY (curriculum_id)
    REFERENCES curricula(id),

    CONSTRAINT fk_curriculum_subjects_subject
    FOREIGN KEY (subject_id)
    REFERENCES subjects(id),

    CONSTRAINT fk_curriculum_subjects_requirement_group
    FOREIGN KEY (requirement_group_id)
    REFERENCES requirement_groups(id),

    CONSTRAINT uk_curriculum_subjects_curriculum_id_subject_id
    UNIQUE (curriculum_id, subject_id)
);

CREATE TABLE assessment_events (
    id BIGSERIAL PRIMARY KEY,
    subject_id BIGINT NOT NULL,
    event_type VARCHAR(255) NOT NULL,
    starts_at TIMESTAMP NOT NULL,
    ends_at TIMESTAMP,
    location VARCHAR(255),
    source_url VARCHAR(2048),
    is_optional BOOLEAN NOT NULL,
    default_included BOOLEAN NOT NULL,

    CONSTRAINT fk_assessment_events_subject
    FOREIGN KEY (subject_id)
    REFERENCES subjects(id),

    CONSTRAINT ck_assessment_events_ends_at_after_starts_at
    CHECK (ends_at IS NULL OR ends_at > starts_at)
);