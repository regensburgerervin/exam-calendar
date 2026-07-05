import { useEffect, useState } from "react";

import {
  getCurriculaByProgram,
  getCurriculumSubjectGroups,
  getFacultiesByUniversity,
  getProgramsByFaculty,
  getUniversities,
} from "../../api/academicCatalogApi";
import {
  type CurriculumSubjectGroupResponse,
  type CurriculumResponse,
  type FacultyResponse,
  type ProgramResponse,
  type UniversityResponse,
} from "../../types/academicCatalog";

import "./AcademicCatalogPage.css";
import type { AssessmentEventResponse } from "../../types/assessmentEvent";
import type { AssessmentEventType } from "../../types/academicEnums";
import { getAssessmentEventsBySubjectIds } from "../../api/assessmentEventApi";

const assessmentEventTypeOptions: {
  type: AssessmentEventType;
  label: string;
}[] = [
  { type: "FINAL_EXAM", label: "Final exams" },
  { type: "MIDTERM", label: "Midterms" },
  { type: "MIDTERM_RETAKE", label: "Retakes" },
  { type: "MIDTERM_SECOND_RETAKE", label: "Second retakes" },
  { type: "ASSIGNMENT_DEADLINE", label: "Assignment deadlines" },
  { type: "OTHER", label: "Other events" },
];

const defaultSelectedEventTypes: AssessmentEventType[] = [
  "MIDTERM",
  "MIDTERM_RETAKE",
];

function AcademicCatalogPage() {
  const [universities, setUniversities] = useState<UniversityResponse[]>([]);
  const [selectedUniversityId, setSelectedUniversityId] = useState<
    number | null
  >(null);
  const [isLoadingUniversities, setIsLoadingUniversities] =
    useState<boolean>(true);
  const [universityErrorMessage, setUniversityErrorMessage] = useState<
    string | null
  >(null);

  const [faculties, setFaculties] = useState<FacultyResponse[]>([]);
  const [selectedFacultyId, setSelectedFacultyId] = useState<number | null>(
    null,
  );
  const [isLoadingFaculties, setIsLoadingFaculties] = useState<boolean>(false);
  const [facultyErrorMessage, setFacultyErrorMessage] = useState<string | null>(
    null,
  );

  const [programs, setPrograms] = useState<ProgramResponse[]>([]);
  const [selectedProgramId, setSelectedProgramId] = useState<number | null>(
    null,
  );
  const [isLoadingPrograms, setIsLoadingPrograms] = useState<boolean>(false);
  const [programErrorMessage, setProgramErrorMessage] = useState<string | null>(
    null,
  );

  const [curricula, setCurricula] = useState<CurriculumResponse[]>([]);
  const [selectedCurriculumId, setSelectedCurriculumId] = useState<
    number | null
  >(null);
  const [isLoadingCurricula, setIsLoadingCurricula] = useState<boolean>(false);
  const [curriculumErrorMessage, setCurriculumErrorMessage] = useState<
    string | null
  >(null);

  const [subjectGroups, setSubjectGroups] = useState<
    CurriculumSubjectGroupResponse[]
  >([]);
  const [isLoadingSubjectGroups, setIsLoadingSubjectGroups] =
    useState<boolean>(false);
  const [subjectGroupErrorMessage, setSubjectGroupErrorMessage] = useState<
    string | null
  >(null);

  const [activeRequirementGroupId, setActiveRequirementGroupId] = useState<
    number | null
  >(null);
  const [selectedSemesterNumber, setSelectedSemesterNumber] = useState<
    number | null
  >(null);

  const [selectedSubjectIds, setSelectedSubjectIds] = useState<number[]>([]);

  const [assessmentEvents, setAssessmentEvents] = useState<
    AssessmentEventResponse[]
  >([]);

  const [isLoadingAssessmentEvents, setIsLoadingAssessmentEvents] =
    useState<boolean>(false);

  const [assessmentEventErrorMessage, setAssessmentEventErrorMessage] =
    useState<string | null>(null);

  const [selectedEventTypes, setSelectedEventTypes] = useState<
    AssessmentEventType[]
  >(defaultSelectedEventTypes);

  const selectedCurriculum = curricula.find(
    (curriculum) => curriculum.id === selectedCurriculumId,
  );

  const semesterNumbers =
    selectedCurriculum === undefined
      ? []
      : Array.from(
          { length: selectedCurriculum.totalSemesters },
          (_, index) => index + 1,
        );

  const visibleSubjectGroups = subjectGroups.filter((group) => {
    if (activeRequirementGroupId === null) {
      return true;
    }

    return group.requirementGroupId === activeRequirementGroupId;
  });

  const subjectsFromVisibleGroups = visibleSubjectGroups.flatMap(
    (group) => group.subjects,
  );

  const semesterFilteredSubjects = subjectsFromVisibleGroups.filter(
    (subject) => {
      if (selectedSemesterNumber === null) {
        return true;
      }

      return subject.recommendedSemester === selectedSemesterNumber;
    },
  );

  const availableSubjects = semesterFilteredSubjects.filter(
    (subject) => !selectedSubjectIds.includes(subject.subjectId),
  );

  const allSubjects = subjectGroups.flatMap((group) => group.subjects);
  const selectedSubjects = allSubjects.filter((subject) =>
    selectedSubjectIds.includes(subject.subjectId),
  );

  const visibleAssessmentEvents = assessmentEvents.filter((assessmentEvent) =>
    selectedEventTypes.includes(assessmentEvent.eventType),
  );

  useEffect(() => {
    getUniversities()
      .then((loadedUniversities) => {
        setUniversities(loadedUniversities);
      })
      .catch((error: unknown) => {
        if (error instanceof Error) {
          setUniversityErrorMessage(error.message);
        } else {
          setUniversityErrorMessage(
            "Unknown error while loading universities.",
          );
        }
      })
      .finally(() => {
        setIsLoadingUniversities(false);
      });
  }, []);

  useEffect(() => {
    if (selectedUniversityId === null) {
      return;
    }

    getFacultiesByUniversity(selectedUniversityId)
      .then((loadedFaculties) => {
        setFaculties(loadedFaculties);
      })
      .catch((error: unknown) => {
        if (error instanceof Error) {
          setFacultyErrorMessage(error.message);
        } else {
          setFacultyErrorMessage("Unknown error while loading faculties.");
        }
      })
      .finally(() => {
        setIsLoadingFaculties(false);
      });
  }, [selectedUniversityId]);

  useEffect(() => {
    if (selectedFacultyId === null) {
      return;
    }

    getProgramsByFaculty(selectedFacultyId)
      .then((loadedPrograms) => {
        setPrograms(loadedPrograms);
      })
      .catch((error: unknown) => {
        if (error instanceof Error) {
          setProgramErrorMessage(error.message);
        } else {
          setProgramErrorMessage("Unknown error while loading programs.");
        }
      })
      .finally(() => {
        setIsLoadingPrograms(false);
      });
  }, [selectedFacultyId]);

  useEffect(() => {
    if (selectedProgramId === null) {
      return;
    }

    getCurriculaByProgram(selectedProgramId)
      .then((loadedCurricula) => {
        setCurricula(loadedCurricula);
      })
      .catch((error: unknown) => {
        if (error instanceof Error) {
          setCurriculumErrorMessage(error.message);
        } else {
          setCurriculumErrorMessage("Unknown error while loading curricula.");
        }
      })
      .finally(() => {
        setIsLoadingCurricula(false);
      });
  }, [selectedProgramId]);

  useEffect(() => {
    if (selectedCurriculumId === null) {
      return;
    }

    getCurriculumSubjectGroups(selectedCurriculumId)
      .then((loadedSubjectGroups) => {
        setSubjectGroups(loadedSubjectGroups);
      })
      .catch((error: unknown) => {
        if (error instanceof Error) {
          setSubjectGroupErrorMessage(error.message);
        } else {
          setSubjectGroupErrorMessage(
            "Unknown error while loading subject groups.",
          );
        }
      })
      .finally(() => {
        setIsLoadingSubjectGroups(false);
      });
  }, [selectedCurriculumId]);

  useEffect(() => {
    if (selectedSubjectIds.length === 0) {
      return;
    }

    let shouldUseResponse = true;

    getAssessmentEventsBySubjectIds(selectedSubjectIds)
      .then((loadedAssessmentEvents) => {
        if (shouldUseResponse) {
          setAssessmentEvents(loadedAssessmentEvents);
        }
      })
      .catch((error: unknown) => {
        if (!shouldUseResponse) {
          return;
        }

        if (error instanceof Error) {
          setAssessmentEventErrorMessage(error.message);
        } else {
          setAssessmentEventErrorMessage(
            "Unknown error while loading assessment events.",
          );
        }
      })
      .finally(() => {
        if (shouldUseResponse) {
          setIsLoadingAssessmentEvents(false);
        }
      });

    return () => {
      shouldUseResponse = false;
    };
  }, [selectedSubjectIds]);

  function handleUniversityChange(
    event: React.ChangeEvent<HTMLSelectElement>,
  ): void {
    const value = event.target.value;

    setSelectedFacultyId(null);
    setFaculties([]);
    setFacultyErrorMessage(null);

    if (value === "") {
      setSelectedUniversityId(null);
      setIsLoadingFaculties(false);
      return;
    }

    const nextUniversityId = Number(value);

    setIsLoadingFaculties(true);
    setSelectedUniversityId(nextUniversityId);
  }

  function handleFacultyChange(
    event: React.ChangeEvent<HTMLSelectElement>,
  ): void {
    const value = event.target.value;

    setSelectedProgramId(null);
    setPrograms([]);
    setProgramErrorMessage(null);

    if (value === "") {
      setSelectedFacultyId(null);
      setIsLoadingPrograms(false);
      return;
    }

    setIsLoadingPrograms(true);
    setSelectedFacultyId(Number(value));
  }

  function handleProgramChange(
    event: React.ChangeEvent<HTMLSelectElement>,
  ): void {
    const value = event.target.value;

    setSelectedCurriculumId(null);
    setCurricula([]);
    setCurriculumErrorMessage(null);

    if (value === "") {
      setSelectedProgramId(null);
      setIsLoadingCurricula(false);
      return;
    }

    setIsLoadingCurricula(true);
    setSelectedProgramId(Number(value));
  }

  function handleCurriculumChange(
    event: React.ChangeEvent<HTMLSelectElement>,
  ): void {
    const value = event.target.value;

    setSubjectGroups([]);
    setSubjectGroupErrorMessage(null);
    setActiveRequirementGroupId(null);
    setSelectedSemesterNumber(null);
    setSelectedSubjectIds([]);

    setAssessmentEvents([]);
    setAssessmentEventErrorMessage(null);
    setIsLoadingAssessmentEvents(false);
    setSelectedEventTypes([...defaultSelectedEventTypes]);

    if (value === "") {
      setSelectedCurriculumId(null);
      setIsLoadingSubjectGroups(false);
      return;
    }

    setSelectedCurriculumId(Number(value));
    setIsLoadingSubjectGroups(true);
  }

  function handleRequirementGroupChange(
    event: React.ChangeEvent<HTMLSelectElement>,
  ): void {
    const value = event.target.value;

    if (value === "") {
      setActiveRequirementGroupId(null);
      return;
    }

    setActiveRequirementGroupId(Number(value));
  }

  function handleSemesterChange(
    event: React.ChangeEvent<HTMLSelectElement>,
  ): void {
    const value = event.target.value;

    if (value === "") {
      setSelectedSemesterNumber(null);
      return;
    }

    setSelectedSemesterNumber(Number(value));
  }

  function handleSubjectToggle(subjectId: number): void {
    const nextSubjectIds = selectedSubjectIds.includes(subjectId)
      ? selectedSubjectIds.filter((id) => id !== subjectId)
      : [...selectedSubjectIds, subjectId];

    applySelectedSubjectIds(nextSubjectIds);
  }

  function handleSubjectRemove(subjectId: number): void {
    const nextSubjectIds = selectedSubjectIds.filter((id) => id !== subjectId);

    applySelectedSubjectIds(nextSubjectIds);
  }

  function handleEventTypeToggle(eventType: AssessmentEventType): void {
    setSelectedEventTypes((previousEventTypes) => {
      if (previousEventTypes.includes(eventType)) {
        return previousEventTypes.filter((type) => type !== eventType);
      }

      return [...previousEventTypes, eventType];
    });
  }

  function applySelectedSubjectIds(nextSubjectIds: number[]): void {
    setSelectedSubjectIds(nextSubjectIds);
    setAssessmentEventErrorMessage(null);

    if (nextSubjectIds.length === 0) {
      setAssessmentEvents([]);
      setIsLoadingAssessmentEvents(false);
      return;
    }

    setAssessmentEvents([]);
    setIsLoadingAssessmentEvents(true);
  }

  return (
    <main className="academic-page">
      <section className="academic-page__header">
        <h1>Academic Catalog</h1>
        <p>
          Select your academic context to start building your exam calendar.
        </p>
      </section>

      <section className="academic-page__panel">
        {isLoadingUniversities && (
          <p className="academic-page__status">Loading universities...</p>
        )}

        {universityErrorMessage !== null && (
          <p className="academic-page__error">{universityErrorMessage}</p>
        )}

        {!isLoadingUniversities && universityErrorMessage === null && (
          <div className="academic-page__field">
            <label className="academic-page__label" htmlFor="university-select">
              University
            </label>

            <select
              id="university-select"
              className="academic-page__select"
              value={selectedUniversityId ?? ""}
              onChange={handleUniversityChange}
            >
              <option value="">Choose a university</option>

              {universities.map((university) => (
                <option key={university.id} value={university.id}>
                  {university.shortName} - {university.name}
                </option>
              ))}
            </select>
          </div>
        )}

        {selectedUniversityId !== null && (
          <div className="academic-page__field">
            <label className="academic-page__label" htmlFor="faculty-select">
              Faculty
            </label>

            {isLoadingFaculties && (
              <p className="academic-page__status">Loading faculties...</p>
            )}

            {facultyErrorMessage !== null && (
              <p className="academic-page__error">{facultyErrorMessage}</p>
            )}

            {!isLoadingFaculties && facultyErrorMessage === null && (
              <select
                id="faculty-select"
                className="academic-page__select"
                value={selectedFacultyId ?? ""}
                onChange={handleFacultyChange}
              >
                <option value="">Choose a faculty</option>

                {faculties.map((faculty) => (
                  <option key={faculty.id} value={faculty.id}>
                    {faculty.shortName} - {faculty.name}
                  </option>
                ))}
              </select>
            )}
          </div>
        )}

        {selectedFacultyId !== null && (
          <div className="academic-page__field">
            <label className="academic-page__label" htmlFor="program-select">
              Program
            </label>

            {isLoadingPrograms && (
              <p className="academic-page__status">Loading programs...</p>
            )}

            {programErrorMessage !== null && (
              <p className="academic-page__error">{programErrorMessage}</p>
            )}

            {!isLoadingPrograms && programErrorMessage === null && (
              <select
                id="program-select"
                className="academic-page__select"
                value={selectedProgramId ?? ""}
                onChange={handleProgramChange}
              >
                <option value="">Choose a program</option>

                {programs.map((program) => (
                  <option key={program.id} value={program.id}>
                    {program.level} - {program.name} - {program.language}
                  </option>
                ))}
              </select>
            )}
          </div>
        )}

        {selectedProgramId !== null && (
          <div className="academic-page__field">
            <label className="academic-page__label" htmlFor="curriculum-select">
              Curriculum
            </label>

            {isLoadingCurricula && (
              <p className="academic-page__status">Loading programs...</p>
            )}

            {curriculumErrorMessage !== null && (
              <p className="academic-page__error">{curriculumErrorMessage}</p>
            )}

            {!isLoadingCurricula && curriculumErrorMessage === null && (
              <select
                id="curriculum-select"
                className="academic-page__select"
                value={selectedCurriculumId ?? ""}
                onChange={handleCurriculumChange}
              >
                <option value="">Choose a curriculum</option>

                {curricula.map((curriculum) => (
                  <option key={curriculum.id} value={curriculum.id}>
                    {curriculum.name}
                  </option>
                ))}
              </select>
            )}
          </div>
        )}

        {selectedCurriculumId !== null && (
          <section className="academic-page__subjects">
            {isLoadingSubjectGroups && (
              <p className="academic-page__status">
                Loading curriculum subjects...
              </p>
            )}

            {subjectGroupErrorMessage !== null && (
              <p className="academic-page__error">{subjectGroupErrorMessage}</p>
            )}

            {!isLoadingSubjectGroups &&
              subjectGroupErrorMessage === null &&
              subjectGroups.length === 0 && (
                <p className="academic-page__status">
                  No subjects found for this curriculum.
                </p>
              )}

            {!isLoadingSubjectGroups &&
              subjectGroupErrorMessage === null &&
              subjectGroups.length > 0 && (
                <div className="academic-page__subject-selection">
                  <div className="academic-page__subject-filters">
                    <div className="academic-page__field">
                      <label
                        className="academic-page__label"
                        htmlFor="requirement-group-select"
                      >
                        Requirement group
                      </label>

                      <select
                        id="requirement-group-select"
                        className="academic-page__select"
                        value={activeRequirementGroupId ?? ""}
                        onChange={handleRequirementGroupChange}
                      >
                        <option value="">All requirement groups</option>

                        {subjectGroups.map((group) => (
                          <option
                            key={group.requirementGroupId}
                            value={group.requirementGroupId}
                          >
                            {group.requirementGroupName}
                          </option>
                        ))}
                      </select>
                    </div>
                    <div className="academic-page__field">
                      <label
                        className="academic-page__label"
                        htmlFor="semester-select"
                      >
                        Semester
                      </label>

                      <select
                        id="semester-select"
                        className="academic-page__select"
                        value={selectedSemesterNumber ?? ""}
                        onChange={handleSemesterChange}
                      >
                        <option value="">All semesters</option>

                        {semesterNumbers.map((semesterNumber) => (
                          <option key={semesterNumber} value={semesterNumber}>
                            Semester {semesterNumber}
                          </option>
                        ))}
                      </select>
                    </div>
                  </div>
                  <div className="academic-page__subject-layout">
                    <section className="academic-page__subject-column">
                      <h2>Available subjects</h2>

                      {availableSubjects.length === 0 ? (
                        <p className="academic-page__status">
                          No available subjects match the current filters.
                        </p>
                      ) : (
                        <div className="academic-page__subject-list">
                          {availableSubjects.map((subject) => (
                            <button
                              key={subject.curriculumSubjectId}
                              type="button"
                              className="academic-page__subject-card"
                              onClick={() =>
                                handleSubjectToggle(subject.subjectId)
                              }
                            >
                              <span className="academic-page__subject-code">
                                {subject.subjectCode}
                              </span>

                              <span className="academic-page__subject-name">
                                {subject.subjectName}
                              </span>

                              <span className="academic-page__subject-meta">
                                {subject.credits} credits
                              </span>
                            </button>
                          ))}
                        </div>
                      )}
                    </section>
                    <section className="academic-page__subject-column">
                      <h2>Selected subjects</h2>

                      {selectedSubjects.length === 0 ? (
                        <p className="academic-page__status">
                          No subjects selected yet.
                        </p>
                      ) : (
                        <div className="academic-page__subject-list">
                          {selectedSubjects.map((subject) => (
                            <div
                              key={subject.curriculumSubjectId}
                              className="academic-page__selected-subject"
                            >
                              <div>
                                <strong>{subject.subjectCode}</strong>
                                <p>{subject.subjectName}</p>
                              </div>

                              <button
                                type="button"
                                onClick={() =>
                                  handleSubjectRemove(subject.subjectId)
                                }
                              >
                                Remove
                              </button>
                            </div>
                          ))}
                        </div>
                      )}
                    </section>
                  </div>
                  {selectedSubjectIds.length > 0 && (
                    <section className="academic-page__events">
                      <div className="academic-page__events-header">
                        <h2>Assessment events</h2>
                        <p>
                          Choose which event types should be included for your
                          selected subjects.
                        </p>
                      </div>

                      <div className="academic-page__event-options">
                        {assessmentEventTypeOptions.map((option) => (
                          <label
                            key={option.type}
                            className="academic-page__event-option"
                          >
                            <input
                              type="checkbox"
                              checked={selectedEventTypes.includes(option.type)}
                              onChange={() =>
                                handleEventTypeToggle(option.type)
                              }
                            />

                            <span>{option.label}</span>
                          </label>
                        ))}
                      </div>

                      {isLoadingAssessmentEvents && (
                        <p className="academic-page__status">
                          Loading assessment events...
                        </p>
                      )}

                      {assessmentEventErrorMessage !== null && (
                        <p className="academic-page__error">
                          {assessmentEventErrorMessage}
                        </p>
                      )}

                      {!isLoadingAssessmentEvents &&
                        assessmentEventErrorMessage === null &&
                        visibleAssessmentEvents.length === 0 && (
                          <p className="academic-page__status">
                            No assessment events match the selected event types.
                          </p>
                        )}

                      {!isLoadingAssessmentEvents &&
                        assessmentEventErrorMessage === null &&
                        visibleAssessmentEvents.length > 0 && (
                          <div className="academic-page__event-list">
                            {visibleAssessmentEvents.map((assessmentEvent) => (
                              <article
                                key={assessmentEvent.id}
                                className="academic-page__event-card"
                              >
                                <div>
                                  <h3 className="academic-page__event-title">
                                    {assessmentEvent.subjectCode} -{" "}
                                    {assessmentEvent.eventType}
                                  </h3>

                                  <p className="academic-page__event-subject">
                                    {assessmentEvent.subjectName}
                                  </p>
                                </div>

                                <div className="academic-page__event-meta">
                                  <span>
                                    Location: {assessmentEvent.location}
                                  </span>

                                  {assessmentEvent.endsAt !== null && (
                                    <span>Ends: {assessmentEvent.endsAt}</span>
                                  )}

                                  {assessmentEvent.location !== null && (
                                    <span>
                                      Location: {assessmentEvent.location}
                                    </span>
                                  )}

                                  {assessmentEvent.optional && (
                                    <span>Optional event</span>
                                  )}

                                  {assessmentEvent.defaultIncluded && (
                                    <span>Included by default</span>
                                  )}
                                </div>
                              </article>
                            ))}
                          </div>
                        )}
                    </section>
                  )}
                </div>
              )}
          </section>
        )}

        {selectedUniversityId !== null && (
          <p className="academic-page__selection-preview">
            Selected university ID: {selectedUniversityId}
          </p>
        )}

        {selectedFacultyId !== null && (
          <p className="academic-page__selection-preview">
            Selected faculty ID: {selectedFacultyId}
          </p>
        )}

        {selectedProgramId !== null && (
          <p className="academic-page__selection-preview">
            Selected program ID: {selectedProgramId}
          </p>
        )}

        {selectedCurriculumId !== null && (
          <p className="academic-page__selection-preview">
            Selected curriculum ID: {selectedCurriculumId}
          </p>
        )}
      </section>
    </main>
  );
}

export default AcademicCatalogPage;
