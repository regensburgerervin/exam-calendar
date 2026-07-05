import type { ChangeEvent, ReactNode } from "react";

import type {
  CurriculumSubjectGroupResponse,
  CurriculumSubjectItemResponse,
} from "../../types/academicCatalog";
import { formatRequirementGroupType, formatTeachingSemester } from "../../utils/academicFormatters";

interface SubjectSelectionSectionProps {
  subjectGroups: CurriculumSubjectGroupResponse[];
  semesterNumbers: number[];
  activeRequirementGroupId: number | null;
  selectedSemesterNumber: number | null;
  availableSubjects: CurriculumSubjectItemResponse[];
  selectedSubjects: CurriculumSubjectItemResponse[];
  isLoadingSubjectGroups: boolean;
  subjectGroupErrorMessage: string | null;
  onRequirementGroupChange: (requirementGroupId: number | null) => void;
  onSemesterChange: (semesterNumber: number | null) => void;
  onSubjectToggle: (subjectId: number) => void;
  onSubjectRemove: (subjectId: number) => void;
  children?: ReactNode;
}

function SubjectSelectionSection({
  subjectGroups,
  semesterNumbers,
  activeRequirementGroupId,
  selectedSemesterNumber,
  availableSubjects,
  selectedSubjects,
  isLoadingSubjectGroups,
  subjectGroupErrorMessage,
  onRequirementGroupChange,
  onSemesterChange,
  onSubjectToggle,
  onSubjectRemove,
  children,
}: SubjectSelectionSectionProps) {
  function handleRequirementGroupSelectChange(
    event: ChangeEvent<HTMLSelectElement>,
  ): void {
    const value = event.target.value;

    if (value === "") {
      onRequirementGroupChange(null);
      return;
    }

    onRequirementGroupChange(Number(value));
  }

  function handleSemesterSelectChange(
    event: ChangeEvent<HTMLSelectElement>,
  ): void {
    const value = event.target.value;

    if (value === "") {
      onSemesterChange(null);
      return;
    }

    onSemesterChange(Number(value));
  }

  return (
    <section className="academic-page__subjects">
      {isLoadingSubjectGroups && (
        <p className="academic-page__status">Loading curriculum subjects...</p>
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
                  onChange={handleRequirementGroupSelectChange}
                >
                  <option value="">All requirement groups</option>

                  {subjectGroups.map((group) => (
                    <option
                      key={group.requirementGroupId}
                      value={group.requirementGroupId}
                    >
                      {formatRequirementGroupType(group.requirementGroupType)}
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
                  onChange={handleSemesterSelectChange}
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
                        onClick={() => onSubjectToggle(subject.subjectId)}
                      >
                        <span className="academic-page__subject-code">
                          {subject.subjectCode}
                        </span>

                        <span className="academic-page__subject-name">
                          {subject.subjectName}
                        </span>

                        <span className="academic-page__subject-meta">
                          {subject.credits} credits
                          {subject.recommendedSemester !== null &&
                            ` · Semester ${subject.recommendedSemester}`}
                          {" · "}
                          {formatTeachingSemester(subject.typicalSemester)}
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
                        <p className="academic-page__subject-meta">
                          {subject.credits} credits
                          {subject.recommendedSemester !== null &&
                            ` · Semester ${subject.recommendedSemester}`}
                          {" · "}
                          {formatTeachingSemester(subject.typicalSemester)}
                        </p>
                        <button
                          type="button"
                          onClick={() => onSubjectRemove(subject.subjectId)}
                        >
                          Remove
                        </button>
                      </div>
                    ))}
                  </div>
                )}
              </section>
            </div>

            {children}
          </div>
        )}
    </section>
  );
}

export default SubjectSelectionSection;
