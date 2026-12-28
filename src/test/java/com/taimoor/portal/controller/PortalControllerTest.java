package com.taimoor.portal.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PortalControllerTest {
    private static final String KEY = "portal-local-2026";
    @Autowired MockMvc mvc;

    private String studentJson(String reg) {
        return "{\"registrationNumber\":\"" + reg + "\",\"fullName\":\"Taimoor\",\"programme\":"
                + "\"BS Software Engineering\",\"semester\":1,\"email\":\"" + reg.toLowerCase()
                + "@example.com\"}";
    }

    private String courseJson(String code, int credits) {
        return "{\"code\":\"" + code + "\",\"title\":\"Course " + code + "\",\"creditHours\":" + credits
                + ",\"semester\":1,\"instructor\":\"Dr. Test\"}";
    }

    private long createStudent(String reg) throws Exception {
        MvcResult result = mvc.perform(post("/api/v1/students").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON).content(studentJson(reg)))
                .andExpect(status().isCreated())
                .andReturn();
        return ((Number) com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.id")).longValue();
    }

    private long createCourse(String code, int credits) throws Exception {
        MvcResult result = mvc.perform(post("/api/v1/courses").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON).content(courseJson(code, credits)))
                .andExpect(status().isCreated())
                .andReturn();
        return ((Number) com.jayway.jsonpath.JsonPath.read(
                result.getResponse().getContentAsString(), "$.id")).longValue();
    }

    private long enrol(long studentId, long courseId) throws Exception {
        MvcResult result = mvc.perform(post("/api/v1/enrolments").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":" + studentId + ",\"courseId\":" + courseId + ",\"semester\":1}"))
                .andExpect(status().isCreated())
                .andReturn();
        return ((Number) com.jayway.jsonpath.JsonPath.read(
                result.getResponse().getContentAsString(), "$.id")).longValue();
    }

    @Test void createStudentReturns201() throws Exception {
        mvc.perform(post("/api/v1/students").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON).content(studentJson("L1F26BSSE0030")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.registrationNumber").value("L1F26BSSE0030"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test void duplicateRegistrationNumberIs409() throws Exception {
        createStudent("L1F26BSSE0031");
        mvc.perform(post("/api/v1/students").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON).content(studentJson("L1F26BSSE0031")))
                .andExpect(status().isConflict());
    }

    @Test void missingApiKeyIs401() throws Exception {
        mvc.perform(get("/api/v1/students")).andExpect(status().isUnauthorized());
    }

    @Test void wrongApiKeyIs401() throws Exception {
        mvc.perform(get("/api/v1/students").header("X-API-Key", "wrong-key"))
                .andExpect(status().isUnauthorized());
    }

    @Test void invalidStudentIs400WithProblemDetail() throws Exception {
        mvc.perform(post("/api/v1/students").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"registrationNumber\":\"x\",\"fullName\":\"\",\"programme\":\"BS\",\"semester\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").exists())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test void studentNotFoundIs404() throws Exception {
        mvc.perform(get("/api/v1/students/99999").header("X-API-Key", KEY))
                .andExpect(status().isNotFound());
    }

    @Test void studentSearchAndPaginationWork() throws Exception {
        createStudent("L1F26BSSE0032");
        createStudent("L1F26BSSE0033");
        mvc.perform(get("/api/v1/students?q=0032&page=0&size=10").header("X-API-Key", KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].registrationNumber").value("L1F26BSSE0032"));
    }

    @Test void fullEnrolmentFlowWorks() throws Exception {
        long studentId = createStudent("L1F26BSSE0034");
        long courseId = createCourse("CP101", 3);
        long enrolmentId = enrol(studentId, courseId);
        mvc.perform(get("/api/v1/enrolments?studentId=" + studentId).header("X-API-Key", KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseCode").value("CP101"));
        // Duplicate enrolment is rejected.
        mvc.perform(post("/api/v1/enrolments").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":" + studentId + ",\"courseId\":" + courseId + ",\"semester\":1}"))
                .andExpect(status().isConflict());
        // Record a grade, then the CGPA endpoint reflects it.
        mvc.perform(post("/api/v1/enrolments/" + enrolmentId + "/grade").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"marks\":88}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.letterGrade").value("A"));
        mvc.perform(get("/api/v1/enrolments/students/" + studentId + "/academic-record")
                        .header("X-API-Key", KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cgpa").value(4.0))
                .andExpect(jsonPath("$.standing").value("Dean's List"));
    }

    @Test void creditLimitReturns409() throws Exception {
        long studentId = createStudent("L1F26BSSE0035");
        for (int i = 0; i < 6; i++) {
            enrol(studentId, createCourse("CP30" + i, 3)); // 18 credits
        }
        long extra = createCourse("CP309", 3);
        mvc.perform(post("/api/v1/enrolments").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":" + studentId + ",\"courseId\":" + extra + ",\"semester\":1}"))
                .andExpect(status().isConflict());
    }

    @Test void attendanceMarkAndSummaryWork() throws Exception {
        long studentId = createStudent("L1F26BSSE0036");
        long courseId = createCourse("CP110", 3);
        long enrolmentId = enrol(studentId, courseId);
        mvc.perform(post("/api/v1/attendance").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"enrolmentId\":" + enrolmentId
                                + ",\"sessionDate\":\"2026-12-21\",\"status\":\"PRESENT\"}"))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/v1/attendance").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"enrolmentId\":" + enrolmentId
                                + ",\"sessionDate\":\"2026-12-22\",\"status\":\"ABSENT\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/v1/attendance/enrolments/" + enrolmentId + "/summary")
                        .header("X-API-Key", KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attendancePercentage").value(50.0))
                .andExpect(jsonPath("$.totalSessions").value(2));
    }

    @Test void timetableConflictIs409() throws Exception {
        long courseId = createCourse("CP120", 3);
        String slot = "{\"courseId\":" + courseId + ",\"dayOfWeek\":\"MONDAY\",\"startTime\":\"09:00\","
                + "\"endTime\":\"10:00\",\"room\":\"Room A\",\"semester\":1}";
        mvc.perform(post("/api/v1/timetable").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON).content(slot))
                .andExpect(status().isCreated());
        String clash = "{\"courseId\":" + courseId + ",\"dayOfWeek\":\"MONDAY\",\"startTime\":\"09:30\","
                + "\"endTime\":\"10:30\",\"room\":\"Room B\",\"semester\":1}";
        mvc.perform(post("/api/v1/timetable").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON).content(clash))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/v1/timetable?semester=1").header("X-API-Key", KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseCode").value("CP120"));
    }

    @Test void noticesListOnlyActiveOnes() throws Exception {
        mvc.perform(post("/api/v1/notices").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Midterm dates\",\"body\":\"Midterms start 25 Jan.\","
                                + "\"category\":\"EXAM\",\"pinned\":true,\"expiresAt\":\"2027-01-31\"}"))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/v1/notices").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Old event\",\"body\":\"Already over.\","
                                + "\"category\":\"EVENT\",\"pinned\":false,\"expiresAt\":\"2026-01-01\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/v1/notices").header("X-API-Key", KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Midterm dates"));
    }

    @Test void adminStatsReflectData() throws Exception {
        long studentId = createStudent("L1F26BSSE0037");
        long courseId = createCourse("CP130", 3);
        enrol(studentId, courseId);
        mvc.perform(get("/api/v1/admin/stats").header("X-API-Key", KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStudents").value(1))
                .andExpect(jsonPath("$.totalCourses").value(1))
                .andExpect(jsonPath("$.activeEnrolments").value(1))
                .andExpect(jsonPath("$.averageCgpa").value(0.0));
    }

    @Test void healthAndDocsArePublic() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }

    @Test void deleteStudentReturns204() throws Exception {
        long studentId = createStudent("L1F26BSSE0038");
        mvc.perform(delete("/api/v1/students/" + studentId).header("X-API-Key", KEY))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/students/" + studentId).header("X-API-Key", KEY))
                .andExpect(status().isNotFound());
    }
}
