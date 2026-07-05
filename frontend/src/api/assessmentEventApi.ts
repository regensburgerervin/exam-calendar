import type { AssessmentEventResponse } from "../types/assessmentEvent";

const apiBaseUrl = import.meta.env.VITE_API_BASE_URL;

export async function getAssessmentEventsBySubjectIds(
    subjectIds: number[]
): Promise<AssessmentEventResponse[]> {
    if (subjectIds.length === 0) {
        return [];
    }

    const params = new URLSearchParams();

    subjectIds.forEach((subjectIds) => {
        params.append("subjectIds", subjectIds.toString());
    });

    const url = `${apiBaseUrl}/api/assessment-events?${params.toString()}`;

    const response = await fetch(url);
    if (!response.ok) {
        throw new Error(
            `Failed to fetch assessment events. Backend responded with status: ${response.status}`
        );
    }

    const data = await response.json();

    return data as AssessmentEventResponse[];
}