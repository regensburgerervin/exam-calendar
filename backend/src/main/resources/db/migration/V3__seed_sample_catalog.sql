INSERT INTO universities (name, short_name)
VALUES ('Budapesti Műszaki és Gazdaságtudományi Egyetem', 'BME');

INSERT INTO faculties (university_id, name, short_name)
VALUES
(
    (SELECT id FROM universities WHERE short_name = 'BME'),
    'Villamosmérnöki és Informatikai Kar',
    'VIK'
),
(
    (SELECT id FROM universities WHERE short_name = 'BME'),
    'Gazdaság- és Társadalomtudományi Kar',
    'GTK'
);

INSERT INTO departments (faculty_id, name, short_name)
VALUES
(
    (SELECT id FROM faculties WHERE short_name = 'VIK'),
    'Automatizálási és Alkalmazott Informatikai Tanszék',
    'AUT'
),
(
    (SELECT id FROM faculties WHERE short_name = 'VIK'),
    'Méréstechnika és Információs Rendszerek Tanszék',
    'MIT'
),
(
    (SELECT id FROM faculties WHERE short_name = 'VIK'),
    'Irányítástechnika és Informatika Tanszék',
    'IIT'
),
(
    (SELECT id FROM faculties WHERE short_name = 'VIK'),
    'Hálózati Rendszerek és Szolgáltatások Tanszék',
    'HIT'
),
(
    (SELECT id FROM faculties WHERE short_name = 'VIK'),
    'Távközlési és Mesterséges Intelligencia Tanszék',
    'TMIT'
),
(
    (SELECT id FROM faculties WHERE short_name = 'VIK'),
    'Számítástudományi és Információelméleti Tanszék',
    'SZIT'
),
(
    (SELECT id FROM faculties WHERE short_name = 'VIK'),
    'Általános VIK tárgyak',
    'VIK-GENERAL'
),
(
    (SELECT id FROM faculties WHERE short_name = 'GTK'),
    'Általános GTK tárgyak',
    'GTK-GENERAL'
);

INSERT INTO programs (faculty_id, name, level, language)
VALUES
(
   (SELECT id FROM faculties WHERE short_name = 'VIK'),
   'Mérnökinformatikus',
   'BSC',
   'HU'
);

INSERT INTO curricula (
    program_id,
    name,
    valid_from_year,
    total_semesters,
    source_url
)
VALUES (
   (
       SELECT id
       FROM programs
       WHERE name = 'Mérnökinformatikus'
         AND level = 'BSC'
         AND language = 'HU'
   ),
   '2022-től felvetteknek',
   2022,
   7,
   'https://www.vik.bme.hu/page/1267/'
);

INSERT INTO requirement_groups (
    curriculum_id,
    name,
    type,
    min_credits,
    min_subjects,
    max_subjects
)
VALUES
(
    (SELECT id FROM curricula WHERE valid_from_year = 2022),
    'Kötelező törzsanyag',
    'MANDATORY_CORE',
    NULL,
    NULL,
    NULL
),
(
    (SELECT id FROM curricula WHERE valid_from_year = 2022),
    'Kötelezően választható szakmai tantárgyak',
    'PROFESSIONAL_REQUIRED_ELECTIVE',
    NULL,
    5,
    NULL
),
(
    (SELECT id FROM curricula WHERE valid_from_year = 2022),
    'Gazdasági és humán kötelező tárgyak',
    'GAZDHUM_MANDATORY',
    NULL,
    NULL,
    NULL
),
(
    (SELECT id FROM curricula WHERE valid_from_year = 2022),
    'Gazdasági és humán választható tárgyak',
    'GAZDHUM_ELECTIVE',
    NULL,
    NULL,
    NULL
),
(
    (SELECT id FROM curricula WHERE valid_from_year = 2022),
    'Szabadon választható tárgyak',
    'FREE_ELECTIVE',
    10,
    NULL,
    NULL
),
(
    (SELECT id FROM curricula WHERE valid_from_year = 2022),
    'Kritériumtárgyak',
    'CRITERION',
    NULL,
    NULL,
    NULL
),
(
    (SELECT id FROM curricula WHERE valid_from_year = 2022),
    'Specializációs tárgyak',
    'SPECIALIZATION',
    NULL,
    NULL,
    NULL
);

INSERT INTO subjects (code, name, credits, offering_department_id)
VALUES
('VITMAB06', 'Kommunikációs hálózatok', 7, (SELECT id FROM departments WHERE short_name = 'TMIT')),
('VIMIAB03', 'Operációs rendszerek', 5, (SELECT id FROM departments WHERE short_name = 'MIT')),
('VITMAB04', 'Adatbázisok', 5, (SELECT id FROM departments WHERE short_name = 'TMIT')),
('VIMIAB04', 'Szoftvertechnológia', 5, (SELECT id FROM departments WHERE short_name = 'MIT')),
('VIAUAB00', 'Szoftvertechnikák', 5, (SELECT id FROM departments WHERE short_name = 'AUT')),
('VIIIAB11', 'Szoftver projekt laboratórium', 4, (SELECT id FROM departments WHERE short_name = 'IIT')),
('VIIIAB12', 'Számítógépes grafika', 5, (SELECT id FROM departments WHERE short_name = 'IIT')),
('VIMIAC16', 'Mesterséges intelligencia', 5, (SELECT id FROM departments WHERE short_name = 'MIT')),
('VIHIAC07', 'IT biztonság', 5, (SELECT id FROM departments WHERE short_name = 'HIT')),

('VIAUAD02', 'Mobil és webes szoftverek', 5, (SELECT id FROM departments WHERE short_name = 'AUT')),
('VIHIAD00', 'Kvantuminformatikai alkalmazások', 5, (SELECT id FROM departments WHERE short_name = 'HIT')),
('VIIIAD01', 'Képfeldolgozás', 5, (SELECT id FROM departments WHERE short_name = 'IIT')),
('VIMIAD03', 'Rendszermodellezés', 5, (SELECT id FROM departments WHERE short_name = 'MIT')),
('VIMIAD04', 'Beágyazott információs rendszerek', 5, (SELECT id FROM departments WHERE short_name = 'MIT')),
('VISZAD01', 'Deklaratív programozás', 5, (SELECT id FROM departments WHERE short_name = 'SZIT')),
('VITMAD01', 'Információs rendszerek üzemeltetése', 5, (SELECT id FROM departments WHERE short_name = 'TMIT')),

('GT55A405', 'Jogi alapismeretek', 3, (SELECT id FROM departments WHERE short_name = 'GTK-GENERAL')),
('GTK-MIKRO-MAKRO', 'Mikro- és makroökonómia B', 3, (SELECT id FROM departments WHERE short_name = 'GTK-GENERAL')),
('GTK-MENEDZSMENT', 'Menedzsment és vállalkozásgazdaságtan', 3, (SELECT id FROM departments WHERE short_name = 'GTK-GENERAL')),
('GTK-PENZUGYEK', 'Pénzügyek', 2, (SELECT id FROM departments WHERE short_name = 'GTK-GENERAL')),
('GTK-KOMMUNIKACIO', 'Kommunikáció', 2, (SELECT id FROM departments WHERE short_name = 'GTK-GENERAL')),

('BME-TESTNEVELES-1', 'Testnevelés 1', 0, (SELECT id FROM departments WHERE short_name = 'VIK-GENERAL')),
('BME-TESTNEVELES-2', 'Testnevelés 2', 0, (SELECT id FROM departments WHERE short_name = 'VIK-GENERAL')),
('BME-SZAKMAI-GYAKORLAT', 'Szakmai gyakorlat', 0, (SELECT id FROM departments WHERE short_name = 'VIK-GENERAL'));

INSERT INTO curriculum_subjects (
    curriculum_id,
    subject_id,
    requirement_group_id,
    recommended_semester,
    is_mandatory,
    typical_semester
)
VALUES
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'VITMAB06'), (SELECT id FROM requirement_groups WHERE type = 'MANDATORY_CORE'), 4, true, 'SPRING'),
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'VIMIAB03'), (SELECT id FROM requirement_groups WHERE type = 'MANDATORY_CORE'), 4, true, 'SPRING'),
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'VITMAB04'), (SELECT id FROM requirement_groups WHERE type = 'MANDATORY_CORE'), 4, true, 'SPRING'),
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'VIMIAB04'), (SELECT id FROM requirement_groups WHERE type = 'MANDATORY_CORE'), 4, true, 'SPRING'),
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'VIAUAB00'), (SELECT id FROM requirement_groups WHERE type = 'MANDATORY_CORE'), 5, true, 'AUTUMN'),
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'VIIIAB11'), (SELECT id FROM requirement_groups WHERE type = 'MANDATORY_CORE'), 5, true, 'AUTUMN'),
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'VIIIAB12'), (SELECT id FROM requirement_groups WHERE type = 'MANDATORY_CORE'), 5, true, 'AUTUMN'),
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'VIMIAC16'), (SELECT id FROM requirement_groups WHERE type = 'MANDATORY_CORE'), 5, true, 'AUTUMN'),
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'VIHIAC07'), (SELECT id FROM requirement_groups WHERE type = 'MANDATORY_CORE'), 5, true, 'AUTUMN');

INSERT INTO curriculum_subjects (
    curriculum_id,
    subject_id,
    requirement_group_id,
    recommended_semester,
    is_mandatory,
    typical_semester
)
VALUES
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'VIAUAD02'), (SELECT id FROM requirement_groups WHERE type = 'PROFESSIONAL_REQUIRED_ELECTIVE'), 6, false, 'SPRING'),
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'VIHIAD00'), (SELECT id FROM requirement_groups WHERE type = 'PROFESSIONAL_REQUIRED_ELECTIVE'), 6, false, 'SPRING'),
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'VIIIAD01'), (SELECT id FROM requirement_groups WHERE type = 'PROFESSIONAL_REQUIRED_ELECTIVE'), 6, false, 'SPRING'),
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'VIMIAD03'), (SELECT id FROM requirement_groups WHERE type = 'PROFESSIONAL_REQUIRED_ELECTIVE'), 6, false, 'SPRING'),
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'VIMIAD04'), (SELECT id FROM requirement_groups WHERE type = 'PROFESSIONAL_REQUIRED_ELECTIVE'), 6, false, 'SPRING'),
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'VISZAD01'), (SELECT id FROM requirement_groups WHERE type = 'PROFESSIONAL_REQUIRED_ELECTIVE'), 6, false, 'SPRING'),
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'VITMAD01'), (SELECT id FROM requirement_groups WHERE type = 'PROFESSIONAL_REQUIRED_ELECTIVE'), 6, false, 'SPRING');

INSERT INTO curriculum_subjects (
    curriculum_id,
    subject_id,
    requirement_group_id,
    recommended_semester,
    is_mandatory,
    typical_semester
)
VALUES
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'GT55A405'), (SELECT id FROM requirement_groups WHERE type = 'GAZDHUM_MANDATORY'), 3, true, 'AUTUMN'),
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'GTK-MIKRO-MAKRO'), (SELECT id FROM requirement_groups WHERE type = 'GAZDHUM_MANDATORY'), 2, true, 'SPRING'),
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'GTK-MENEDZSMENT'), (SELECT id FROM requirement_groups WHERE type = 'GAZDHUM_MANDATORY'), 4, true, 'SPRING'),

((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'GTK-PENZUGYEK'), (SELECT id FROM requirement_groups WHERE type = 'GAZDHUM_ELECTIVE'), NULL, false, 'BOTH'),
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'GTK-KOMMUNIKACIO'), (SELECT id FROM requirement_groups WHERE type = 'GAZDHUM_ELECTIVE'), NULL, false, 'BOTH'),

((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'BME-TESTNEVELES-1'), (SELECT id FROM requirement_groups WHERE type = 'CRITERION'), 1, true, 'AUTUMN'),
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'BME-TESTNEVELES-2'), (SELECT id FROM requirement_groups WHERE type = 'CRITERION'), 2, true, 'SPRING'),
((SELECT id FROM curricula WHERE valid_from_year = 2022), (SELECT id FROM subjects WHERE code = 'BME-SZAKMAI-GYAKORLAT'), (SELECT id FROM requirement_groups WHERE type = 'CRITERION'), 6, true, 'BOTH');

INSERT INTO assessment_events (
    subject_id,
    event_type,
    starts_at,
    ends_at,
    location,
    source_url,
    is_optional,
    default_included
)
VALUES
(
    (SELECT id FROM subjects WHERE code = 'VITMAB04'),
    'MIDTERM',
    '2026-10-15 10:00',
    '2026-10-15 12:00',
    'BME I épület',
    'https://www.vik.bme.hu/page/1267/',
    false,
    true
),
(
    (SELECT id FROM subjects WHERE code = 'VITMAB04'),
    'MIDTERM_RETAKE',
    '2026-11-20 10:00',
    '2026-11-20 12:00',
    'BME I épület',
    'https://www.vik.bme.hu/page/1267/',
    false,
    true
),
(
    (SELECT id FROM subjects WHERE code = 'VITMAB04'),
    'MIDTERM_SECOND_RETAKE',
    '2026-12-05 10:00',
    '2026-12-05 12:00',
    'BME I épület',
    'https://www.vik.bme.hu/page/1267/',
    true,
    false
),
(
    (SELECT id FROM subjects WHERE code = 'VIMIAB04'),
    'FINAL_EXAM',
    '2027-01-08 09:00',
    '2027-01-08 11:00',
    'BME Q épület',
    'https://www.vik.bme.hu/page/1267/',
    false,
    true
),
(
    (SELECT id FROM subjects WHERE code = 'VIMIAB03'),
    'MIDTERM',
    '2026-10-22 14:00',
    '2026-10-22 16:00',
    'BME I épület',
    'https://www.vik.bme.hu/page/1267/',
    false,
    true
),
(
    (SELECT id FROM subjects WHERE code = 'VITMAD01'),
    'MIDTERM',
    '2026-10-29 12:00',
    '2026-10-29 14:00',
    'BME I épület',
    'https://www.vik.bme.hu/page/1267/',
    false,
    true
),
(
    (SELECT id FROM subjects WHERE code = 'VITMAD01'),
    'MIDTERM_SECOND_RETAKE',
    '2026-12-10 12:00',
    '2026-12-10 14:00',
    'BME I épület',
    'https://www.vik.bme.hu/page/1267/',
    true,
    false
);