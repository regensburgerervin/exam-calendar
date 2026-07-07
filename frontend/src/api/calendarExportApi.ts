import type { CalendarExportRequest } from "../types/calendarExport";

const apiBaseUrl = import.meta.env.VITE_API_BASE_URL;

export async function exportAssessmentEventsAsIcs(
    request: CalendarExportRequest
): Promise<Blob> {
    const url = `${apiBaseUrl}/api/calendar-export/ics`;

    const response = await fetch(url, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Accept": "text/calendar",
        },
        body: JSON.stringify(request),
    });

    if (!response.ok) {
        throw new Error("Failed to export calendar.");
    }

    return response.blob();
}