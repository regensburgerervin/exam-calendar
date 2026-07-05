import { useEffect, useState } from "react";

import { getUniversities } from "../../api/academicCatalogApi";
import type { UniversityResponse } from "../../types/academicCatalog";

import "./AcademicCatalogPage.css";

function AcademicCatalogPage() {
  const [universities, setUniversities] = useState<UniversityResponse[]>([]);

  const [selectedUniversityId, setSelectedUniversityId] = useState<number | null>(null);

  const [isLoadingUniversities, setIsLoadingUniversities] = useState<boolean>(true);

  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    getUniversities()
      .then((loadedUniversities) => {
        setUniversities(loadedUniversities);
      })
      .catch((error: unknown) => {
        if (error instanceof Error) {
          setErrorMessage(error.message);
        } else {
          setErrorMessage("Unknown error while loading universities.");
        }
      })
      .finally(() => {
        setIsLoadingUniversities(false);
      });
  }, []);

  function handleUniversityChange(
    event: React.ChangeEvent<HTMLSelectElement>,
  ): void {
    const value = event.target.value;

    if (value === "") {
      setSelectedUniversityId(null);
      return;
    }

    setSelectedUniversityId(Number(value));
  }

  return (
    <main className="academic-page">
      <section className="academic-page__header">
        <h1>Academic Catalog</h1>
        <p>
          Select your university to start building your exam calendar from the
          academic catalog.
        </p>
      </section>

      <section className="academic-page__panel">
        {isLoadingUniversities && (
          <p className="academic-page__status">Loading universities...</p>
        )}

        {errorMessage !== null && (
          <p className="academic-page__error">{errorMessage}</p>
        )}

        {!isLoadingUniversities && errorMessage === null && (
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
          <p className="academic-page__selection-preview">
            Selected university ID: {selectedUniversityId}
          </p>
        )}
      </section>
    </main>
  );
}

export default AcademicCatalogPage;
