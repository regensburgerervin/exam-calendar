package hu.regensburger.examcalendar.curriculum;

import java.util.List;

public record CurriculumSubjectGroupResponse(
        Long requirementGroupId,
        String requirementGroupName,
        String requirementGroupType,
        Integer minCredits,
        Integer minSubjects,
        Integer maxSubjects,
        List<CurriculumSubjectItemResponse> subjects
) {
}
