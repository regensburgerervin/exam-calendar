export type ProgramLevel = "BSC" | "MSC" | "PHD" | "OTHER";

export type ProgramLanguage = "HU" | "EN";

export type AssessmentEventType =
    | "FINAL_EXAM"
    | "MIDTERM"
    | "MIDTERM_RETAKE"
    | "MIDTERM_SECOND_RETAKE"
    | "ASSIGNMENT_DEADLINE"
    | "OTHER";

export type RequirementGroupType =
    | "MANDATORY_CORE"
    | "PROFESSIONAL_REQUIRED_ELECTIVE"
    | "FINANCIAL_AND_SOCIAL_MANDATORY"
    | "FINANCIAL_AND_SOCIAL_ELECTIVE"
    | "FREE_ELECTIVE"
    | "CRITERION"
    | "SPECIALIZATION";

export type TeachingSemester =
    | "AUTUMN"
    | "SPRING"
    | "BOTH"
    | "UNKNOWN";