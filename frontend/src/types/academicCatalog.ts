import type { ProgramLanguage, ProgramLevel, RequirementGroupType, TeachingSemester } from "./academicEnums";

export interface UniversityResponse {
    id: number;
    name: string;
    shortName: string;
}

export interface FacultyResponse {
    id: number;
    universityId: number;
    universityShortName: string;
    name: string;
    shortName: string;
}

export interface DepartmentResponse {
    id: number;
    facultyId: number;
    facultyShortName: string;
    universityId: number;
    universityShortName: string;
    name: string;
    shortName: string;
}

export interface ProgramResponse {
    id: number;
    facultyId: number;
    facultyShortName: string;
    universityId: number;
    universityShortName: string;
    name: string;
    level: ProgramLevel;
    language: ProgramLanguage;
}

export interface CurriculumResponse {
    id: number;
    programId: number;
    programName: string;
    programLevel: ProgramLevel;
    programLanguage: ProgramLanguage;
    facultyId: number;
    facultyShortName: string;
    universityId: number;
    universityShortName: string;
    name: string;
    validFromYear: number;
    totalSemesters: number;
    sourceUrl: string | null;
}

export interface CurriculumSubjectGroupResponse {
    requirementGroupId: number;
    requirementGroupName: string;
    requirementGroupType: RequirementGroupType;
    minCredits: number | null;
    minSubjects: number | null;
    maxSubjects: number | null;
    subjects: CurriculumSubjectItemResponse[];
}

export interface CurriculumSubjectItemResponse {
    curriculumSubjectId: number;
    curriculumId: number;
    subjectId: number;
    subjectCode: string;
    subjectName: string;
    credits: number;
    offeringDepartmentId: number | null;
    offeringDepartmentShortName: string | null;
    offeringFacultyId: number | null;
    offeringFacultyShortName: string | null;
    offeringUniversityId: number | null;
    offeringUniversityShortName: string | null;
    recommendedSemester: number | null;
    mandatory: boolean;
    typicalSemester: TeachingSemester;
}