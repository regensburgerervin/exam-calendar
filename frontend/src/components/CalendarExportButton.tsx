import { useState } from "react"
import { exportAssessmentEventsAsIcs } from "../api/calendarExportApi";

interface CalendarExportButtonProps {
    assessmentEventIds: number[],
    calendarName?: string,
    disabled?: boolean
}

function CalendarExportButton({
    assessmentEventIds,
    calendarName = "Exam Calendar",
    disabled = false,
}: CalendarExportButtonProps) {
    const [isExporting, setIsExporting] = useState<boolean>(false);
    const [error, setError] = useState<string | null>(null);

    const isDisabled = disabled || isExporting || assessmentEventIds.length === 0;

    async function handleExportClick() {
        if (assessmentEventIds.length === 0) {
            return;
        }
        
        try {
            setError(null);
            setIsExporting(true);

            const blob = await exportAssessmentEventsAsIcs({
                assessmentEventIds,
                calendarName,
            });

            downloadBlob(blob, "exam-calendar.ics");
        } catch (error: unknown) {
            if (error instanceof Error) {
                setError(error.message);
            } else {
                setError("Could not export calendar. Please try again.");
            } 
        } finally {
            setIsExporting(false);
        }
    }

    return (
        <div>
            <button
                type="button"
                onClick={handleExportClick}
                disabled={isDisabled}
            >
                {isExporting ? "Exporting..." : "Export to calendar (.ics)"}
            </button>

            {error !== null && (
                <p role="alert">
                    {error}
                </p>
            )}
        </div>
    )
}

function downloadBlob(blob: Blob, filename: string): void {
    const objectUrl = URL.createObjectURL(blob);

    const link = document.createElement("a");
    link.href = objectUrl;
    link.download = filename;

    document.body.appendChild(link);
    link.click();

    document.body.removeChild(link);
    URL.revokeObjectURL(objectUrl);
}

export default CalendarExportButton;