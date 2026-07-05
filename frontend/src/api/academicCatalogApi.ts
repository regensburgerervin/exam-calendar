import type { CurriculumResponse, CurriculumSubjectGroupResponse, FacultyResponse, ProgramResponse, UniversityResponse } from "../types/academicCatalog";
import { fetchJson } from "./apiClient";

export async function getUniversities(): Promise<UniversityResponse[]> {
    return fetchJson<UniversityResponse[]>(
        "/api/universities",
        "universities"
    );
}

export async function getFacultiesByUniversity(universityId: number): Promise<FacultyResponse[]> {
    return fetchJson<FacultyResponse[]>(
        `/api/faculties?universityId=${universityId}`,
        "faculties"
    );
}

export async function getProgramsByFaculty(facultyId: number): Promise<ProgramResponse[]> {
    return fetchJson<ProgramResponse[]>(
        `/api/programs?facultyId=${facultyId}`,
        "programs"
    );
}

export async function getCurriculaByProgram(programId: number): Promise<CurriculumResponse[]> {
    return fetchJson<CurriculumResponse[]>(
        `/api/curricula?programId=${programId}`,
        "curricula"
    );
}

export async function getCurriculumSubjectGroups(curriculumId: number): Promise<CurriculumSubjectGroupResponse[]> {
    return fetchJson<CurriculumSubjectGroupResponse[]>(
        `/api/curricula/${curriculumId}/subjects`,
        "curriculum subject groups"
    )
}