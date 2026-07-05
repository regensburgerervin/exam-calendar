package hu.regensburger.examcalendar.catalog;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql("/test-data/academic-catalog-test-data.sql")
class AcademicCatalogEndpointIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getUniversitiesReturnsTestUniversity() throws Exception {
        mockMvc.perform(get("/api/universities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].shortName", hasItem("TSTU")))
                .andExpect(jsonPath("$[*].name", hasItem("Test University")));
    }

    @Test
    void getFacultiesByUniversityIdReturnsTestFaculty() throws Exception {
        mockMvc.perform(get("/api/faculties")
                        .param("universityId", "-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(-1001))
                .andExpect(jsonPath("$[0].universityId").value(-1))
                .andExpect(jsonPath("$[0].universityShortName").value("TSTU"))
                .andExpect(jsonPath("$[0].shortName").value("TSTENG"))
                .andExpect(jsonPath("$[0].name").value("Test Faculty of Engineering"));
    }

    @Test
    void getDepartmentsByFacultyIdReturnsTestDepartments() throws Exception {
        mockMvc.perform(get("/api/departments")
                        .param("facultyId", "-1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].shortName", hasItem("TSTSOFT")))
                .andExpect(jsonPath("$[*].shortName", hasItem("TSTMATH")))
                .andExpect(jsonPath("$[*].facultyShortName", hasItem("TSTENG")))
                .andExpect(jsonPath("$[*].universityShortName", hasItem("TSTU")));
    }

    @Test
    void getProgramsByFacultyIdReturnsTestProgram() throws Exception {
        mockMvc.perform(get("/api/programs")
                        .param("facultyId", "-1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(-3001))
                .andExpect(jsonPath("$[0].facultyId").value(-1001))
                .andExpect(jsonPath("$[0].facultyShortName").value("TSTENG"))
                .andExpect(jsonPath("$[0].universityId").value(-1))
                .andExpect(jsonPath("$[0].universityShortName").value("TSTU"))
                .andExpect(jsonPath("$[0].name").value("Test Computer Engineering"))
                .andExpect(jsonPath("$[0].level").value("BSC"))
                .andExpect(jsonPath("$[0].language").value("HU"));
    }

    @Test
    void getCurriculaByProgramIdReturnsTestCurriculum() throws Exception {
        mockMvc.perform(get("/api/curricula")
                        .param("programId", "-3001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(-4001))
                .andExpect(jsonPath("$[0].programId").value(-3001))
                .andExpect(jsonPath("$[0].programName").value("Test Computer Engineering"))
                .andExpect(jsonPath("$[0].programLevel").value("BSC"))
                .andExpect(jsonPath("$[0].programLanguage").value("HU"))
                .andExpect(jsonPath("$[0].facultyId").value(-1001))
                .andExpect(jsonPath("$[0].facultyShortName").value("TSTENG"))
                .andExpect(jsonPath("$[0].universityId").value(-1))
                .andExpect(jsonPath("$[0].universityShortName").value("TSTU"))
                .andExpect(jsonPath("$[0].name").value("Test Curriculum 2026"))
                .andExpect(jsonPath("$[0].validFromYear").value(2026))
                .andExpect(jsonPath("$[0].totalSemesters").value(7))
                .andExpect(jsonPath("$[0].sourceUrl").value("https://example.com/test-curriculum"));
    }

    @Test
    void getCurriculumSubjectsReturnsGroupedTestSubjects() throws Exception {
        mockMvc.perform(get("/api/curricula/{curriculumId}/subjects", -4001))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].requirementGroupType", hasItem("MANDATORY_CORE")))
                .andExpect(jsonPath("$[*].requirementGroupType", hasItem("PROFESSIONAL_REQUIRED_ELECTIVE")))
                .andExpect(jsonPath("$[*].requirementGroupType", hasItem("FINANCIAL_AND_SOCIAL_MANDATORY")))
                .andExpect(jsonPath("$[*].subjects[*].subjectId", hasItem(-6001)))
                .andExpect(jsonPath("$[*].subjects[*].subjectId", hasItem(-6002)))
                .andExpect(jsonPath("$[*].subjects[*].subjectId", hasItem(-6003)))
                .andExpect(jsonPath("$[*].subjects[*].subjectCode", hasItem("TEST101")))
                .andExpect(jsonPath("$[*].subjects[*].subjectCode", hasItem("TEST102")))
                .andExpect(jsonPath("$[*].subjects[*].subjectCode", hasItem("TEST201")))
                .andExpect(jsonPath("$[*].subjects[*].subjectName", hasItem("Test Databases")))
                .andExpect(jsonPath("$[*].subjects[*].subjectName", hasItem("Test Software Engineering")))
                .andExpect(jsonPath("$[*].subjects[*].subjectName", hasItem("Test Economics")));
    }

    @Test
    void getAssessmentEventsBySubjectIdsReturnsTestEvents() throws Exception {
        mockMvc.perform(get("/api/assessment-events")
                        .param("subjectIds", "-6001,-6002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].subjectId", hasItem(-6001)))
                .andExpect(jsonPath("$[*].subjectId", hasItem(-6002)))
                .andExpect(jsonPath("$[*].subjectCode", hasItem("TEST101")))
                .andExpect(jsonPath("$[*].subjectCode", hasItem("TEST102")))
                .andExpect(jsonPath("$[*].subjectName", hasItem("Test Databases")))
                .andExpect(jsonPath("$[*].subjectName", hasItem("Test Software Engineering")))
                .andExpect(jsonPath("$[*].eventType", hasItem("MIDTERM")))
                .andExpect(jsonPath("$[*].eventType", hasItem("MIDTERM_RETAKE")))
                .andExpect(jsonPath("$[*].eventType", hasItem("FINAL_EXAM")));
    }
}