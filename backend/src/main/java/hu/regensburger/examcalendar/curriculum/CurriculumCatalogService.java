package hu.regensburger.examcalendar.curriculum;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CurriculumCatalogService {

    private final CurriculumSubjectRepository curriculumSubjectRepository;

    public CurriculumCatalogService(CurriculumSubjectRepository curriculumSubjectRepository) {
        this.curriculumSubjectRepository = curriculumSubjectRepository;
    }

    @Transactional(readOnly = true)
    public List<CurriculumSubjectGroupResponse> getSubjectsByCurriculumId(Long curriculumId) {
        List<CurriculumSubject> curriculumSubjects =
                curriculumSubjectRepository.findByCurriculum_Id(curriculumId);

        Map<RequirementGroup, List<CurriculumSubject>> subjectsByRequirementGroup =
                curriculumSubjects.stream()
                        .collect(Collectors.groupingBy(CurriculumSubject::getRequirementGroup));

        return subjectsByRequirementGroup.entrySet()
                .stream()
                .map(entry -> toGroupResponse(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(CurriculumSubjectGroupResponse::requirementGroupType))
                .toList();
    }

    private CurriculumSubjectGroupResponse toGroupResponse(
            RequirementGroup requirementGroup,
            List<CurriculumSubject> curriculumSubjects
    ) {
        List<CurriculumSubjectItemResponse> subjectResponses = curriculumSubjects.stream()
                .sorted(
                        Comparator
                                .comparing(
                                        CurriculumSubject::getRecommendedSemester,
                                        Comparator.nullsLast(Integer::compareTo)
                                )
                                .thenComparing(curriculumSubject -> curriculumSubject.getSubject().getName())
                )
                .map(this::toItemResponse)
                .toList();

        return new CurriculumSubjectGroupResponse(
                requirementGroup.getId(),
                requirementGroup.getName(),
                requirementGroup.getType().name(),
                requirementGroup.getMinCredits(),
                requirementGroup.getMinSubjects(),
                requirementGroup.getMaxSubjects(),
                subjectResponses
        );
    }

    private CurriculumSubjectItemResponse toItemResponse(CurriculumSubject curriculumSubject) {
        return new CurriculumSubjectItemResponse(
                curriculumSubject.getId(),
                curriculumSubject.getCurriculum().getId(),
                curriculumSubject.getSubject().getId(),
                curriculumSubject.getSubject().getCode(),
                curriculumSubject.getSubject().getName(),
                curriculumSubject.getSubject().getCredits(),
                curriculumSubject.getSubject().getOfferingDepartment().getId(),
                curriculumSubject.getSubject().getOfferingDepartment().getShortName(),
                curriculumSubject.getSubject().getOfferingDepartment().getFaculty().getId(),
                curriculumSubject.getSubject().getOfferingDepartment().getFaculty().getShortName(),
                curriculumSubject.getSubject().getOfferingDepartment().getFaculty().getUniversity().getId(),
                curriculumSubject.getSubject().getOfferingDepartment().getFaculty().getUniversity().getShortName(),
                curriculumSubject.getRecommendedSemester(),
                curriculumSubject.isMandatory(),
                enumNameOrNull(curriculumSubject.getTypicalSemester())
        );
    }

    private String enumNameOrNull(Enum<?> value) {
        return value == null ? null : value.name();
    }
}
