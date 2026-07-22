package hu.regensburger.examcalendar.assessment.importing.source.csv;

import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportCandidate;
import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportError;
import hu.regensburger.examcalendar.assessment.importing.source.AssessmentEventSourceAdapter;
import hu.regensburger.examcalendar.assessment.importing.source.AssessmentEventSourceReadResult;
import hu.regensburger.examcalendar.assessment.importing.source.SourceReadException;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class CsvAssessmentEventSourceAdapter implements AssessmentEventSourceAdapter<Reader> {
    private final Reader source;
    private final String sourceName;
    private final CsvAssessmentEventRowMapper rowMapper;

    public CsvAssessmentEventSourceAdapter(Reader source, String sourceName) {
        this.source = source;
        this.sourceName = sourceName;
        rowMapper = new CsvAssessmentEventRowMapper();

        if (source == null) {
            throw new IllegalArgumentException(
                    "source must not be null"
            );
        }

        if (sourceName == null || sourceName.isBlank()) {
            throw new IllegalArgumentException(
                    "sourceName must not be null or blank"
            );
        }
    }

    private static final CSVFormat CSV_FORMAT = CSVFormat.RFC4180.builder()
            .setHeader()
            .setSkipHeaderRecord(true)
            .setTrim(true)
            .get();

    @Override
    public AssessmentEventSourceReadResult read() {
        try (CSVParser parser = CSV_FORMAT.parse(source)) {
            validateRequiredHeaders(parser);

            List<CSVRecord> records = parser.getRecords();

            List<AssessmentEventImportCandidate> candidates = new ArrayList<>();
            List<AssessmentEventImportError> errors = new ArrayList<>();
            int rejectedCount = 0;

            for (CSVRecord record : records) {
                int sourceRowNumber = Math.toIntExact(record.getRecordNumber() + 1);
                CsvRowMappingResult mappingResult = rowMapper.map(record, sourceRowNumber, sourceName);

                if (mappingResult.isSuccessful()) {
                    candidates.add(mappingResult.candidate());
                } else {
                    rejectedCount++;
                    errors.addAll(mappingResult.errors());
                }
            }

            int receivedCount = records.size();

            return new AssessmentEventSourceReadResult(
                receivedCount,
                rejectedCount,
                candidates,
                errors
            );
        } catch (UncheckedIOException exception) {
            throw new SourceReadException(
                "Could not read assessment-event CSV source '"
                    + sourceName + "'",
                    exception.getCause()
            );
        } catch (IOException exception) {
            throw new SourceReadException(
                "Could not read assessment-event CSV source '"
                    + sourceName + "'",
                    exception
            );
        }
    }

    private void validateRequiredHeaders(CSVParser parser) {
        Set<String> actualHeaders = parser.getHeaderMap().keySet();

        List<String> missingHeaders = CsvAssessmentEventColumn.requiredHeaders()
                .stream()
                .filter(requiredHeader -> !actualHeaders.contains(requiredHeader))
                .sorted()
                .toList();

        if (missingHeaders.isEmpty()) {
            return;
        }

        throw new SourceReadException(
                "CSV source '" + sourceName
                        + "' is missing required headers: "
                        + String.join(", ", missingHeaders)
        );
    }
}
