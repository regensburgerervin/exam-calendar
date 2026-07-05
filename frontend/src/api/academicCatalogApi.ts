import type { CurriculumResponse, CurriculumSubjectGroupResponse, FacultyResponse, ProgramResponse, UniversityResponse } from "../types/academicCatalog";

const apiBaseUrl = import.meta.env.VITE_API_BASE_URL;

export async function getUniversities(): Promise<UniversityResponse[]> {
    const url = `${apiBaseUrl}/api/universities`;

    const response = await fetch(url);
    if (!response.ok) {
        throw new Error(
            `Failed to fetch universities. Backend responded with status: ${response.status}`
        );
    }

    const data = await response.json();

    return data as UniversityResponse[];
}

export async function getFacultiesByUniversity(universityId: number): Promise<FacultyResponse[]> {
    const url = `${apiBaseUrl}/api/faculties?universityId=${universityId}`;
    
    const response = await fetch(url);
    if (!response.ok) {
        throw new Error(
            `Failed to fetch faculties. Backend responded with status: ${response.status}`
        );
    }

    const data = await response.json();

    return data as FacultyResponse[];
}

export async function getProgramsByFaculty(facultyId: number): Promise<ProgramResponse[]> {
    const url = `${apiBaseUrl}/api/programs?facultyId=${facultyId}`;

    const response = await fetch(url);
    if (!response.ok) {
        throw new Error(
            `Failed to fetch programs. Backend responded with status: ${response.status}`
        );
    }

    const data = await response.json();

    return data as ProgramResponse[];
}

export async function getCurriculaByProgram(programId: number): Promise<CurriculumResponse[]> {
    const url = `${apiBaseUrl}/api/curricula?programId=${programId}`;

    const response = await fetch(url);
    if (!response.ok) {
        throw new Error(
            `Failed to fetch curricula. Backend responded with status: ${response.status}`
        );
    }

    const data = await response.json();

    return data as CurriculumResponse[];
}

export async function getCurriculumSubjectGroups(curriculumId: number): Promise<CurriculumSubjectGroupResponse[]> {
    const url = `${apiBaseUrl}/api/curricula/${curriculumId}/subjects`;

    const response = await fetch(url);
    if (!response.ok) {
        throw new Error(
            `Failed to fetch curriculum subject groups. Backend responded with status: ${response.status}`
        );
    }

    const data = await response.json();

    return data as CurriculumSubjectGroupResponse[];
}