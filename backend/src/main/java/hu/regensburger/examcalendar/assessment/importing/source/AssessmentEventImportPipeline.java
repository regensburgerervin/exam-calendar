package hu.regensburger.examcalendar.assessment.importing.source;

import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportError;
import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportResult;
import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class AssessmentEventImportPipeline {

    private final AssessmentEventImportService importService;

    public AssessmentEventImportPipeline(AssessmentEventImportService importService) {
        this.importService = importService;
    }

    public AssessmentEventImportPipelineResult importFrom(AssessmentEventSourceAdapter sourceAdapter) {
        Objects.requireNonNull(
                sourceAdapter,
                "sourceAdapter must not be null"
        );

        AssessmentEventSourceReadResult sourceReadResult = sourceAdapter.read();

        if (sourceReadResult.candidates().isEmpty()) {
            return new AssessmentEventImportPipelineResult(
                    sourceReadResult.receivedCount(),
                    0,
                    0,
                    sourceReadResult.rejectedCount(),
                    sourceReadResult.errors()
            );
        }

        AssessmentEventImportResult importResult =
                importService.importCandidates(sourceReadResult.candidates());

        List<AssessmentEventImportError> combinedErrors = new ArrayList<>(sourceReadResult.errors());

        combinedErrors.addAll(importResult.errors());

        int finalRejectedCount = sourceReadResult.rejectedCount() + importResult.rejectedCount();

        return new AssessmentEventImportPipelineResult(
                sourceReadResult.receivedCount(),
                importResult.importedCount(),
                importResult.duplicateCount(),
                finalRejectedCount,
                combinedErrors
        );
    }
}
