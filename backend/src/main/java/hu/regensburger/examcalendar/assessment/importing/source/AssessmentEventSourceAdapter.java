package hu.regensburger.examcalendar.assessment.importing.source;

public interface AssessmentEventSourceAdapter<S> {

    AssessmentEventSourceReadResult read(S source);
}
