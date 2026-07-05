import { useEffect, useState } from "react";

import {
  getFacultiesByUniversity,
  getUniversities,
} from "../../api/academicCatalogApi";
import type { FacultyResponse, UniversityResponse } from "../../types/academicCatalog";

import "./AcademicCatalogPage.css";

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

  function handleFacultyChange(event: React.ChangeEvent<HTMLSelectElement>): void {
    const value = event.target.value;

    if (value === "") {
      setSelectedFacultyId(null);
      return;
    }

    setSelectedFacultyId(Number(value));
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
            <label
              className="academic-page__label"
              htmlFor="university-select"
            >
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
      </section>
    </main>
  );
}

export default AcademicCatalogPage;
