import type { AssessmentEventType, ProgramLanguage, ProgramLevel, RequirementGroupType, TeachingSemester } from "../types/academicEnums";

export function formatAssessmentEventType(eventType: AssessmentEventType): string {
  switch (eventType) {
    case "FINAL_EXAM":
      return "Final exam";
    case "MIDTERM":
      return "Midterm";
    case "MIDTERM_RETAKE":
      return "Retake";
    case "MIDTERM_SECOND_RETAKE":
      return "Second retake";
    case "ASSIGNMENT_DEADLINE":
      return "Assignment deadline";
    case "OTHER":
      return "Other event";
  }
}

export function formatProgramLevel(level: ProgramLevel): string {
    switch (level) {
        case "BSC":
            return "BSc";
        case "MSC":
            return "MSc";
        case "PHD":
            return "PhD";
        case "OTHER":
            return "Other";
    }
}

export function formatProgramLanguage(language: ProgramLanguage): string {
    switch (language) {
        case "HU":
            return "Hungarian";
        case "EN":
            return "English";
    }
}

export function formatRequirementGroupType(requirementGroupType: RequirementGroupType): string {
    switch (requirementGroupType) {
        case "MANDATORY_CORE":
            return "Mandatory core";
        case "PROFESSIONAL_REQUIRED_ELECTIVE":
            return "Professional required elective";
        case "FINANCIAL_AND_SOCIAL_MANDATORY":
            return "Financial and social mandatory";
        case "FINANCIAL_AND_SOCIAL_ELECTIVE":
            return "Financial and social elective";
        case "FREE_ELECTIVE":
            return "Free elective";
        case "CRITERION":
            return "Criterion requirement";
        case "SPECIALIZATION":
            return "Specialization";
    }
}

export function formatTeachingSemester(teachingSemester: TeachingSemester): string {
    switch (teachingSemester) {
        case "AUTUMN":
            return "Autumn";
        case "SPRING":
            return "Spring";
        case "BOTH":
            return "Both";
        case "UNKNOWN":
            return "Unknown";
    }
}

export function formatDateTime(dateTime: string): string {
    const date = new Date(dateTime);

    return new Intl.DateTimeFormat("hu-HU", {
        year: "numeric",
        month: "2-digit",
        day: "2-digit",
        hour: "2-digit",
        minute: "2-digit",
    }).format(date);
}