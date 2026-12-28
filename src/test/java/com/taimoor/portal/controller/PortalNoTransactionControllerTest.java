package com.taimoor.portal.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Regression test for the lazy-loading bug found by the live smoke test:
 * with open-in-view=false, mapping an entity to its response DTO after the
 * service transaction ends throws LazyInitializationException (HTTP 500) when
 * the DTO reads a lazy association. The @Transactional test classes mask this
 * because the test transaction keeps the session open, so this class runs
 * WITHOUT @Transactional, like the real app.
 */
@SpringBootTest
@AutoConfigureMockMvc
class PortalNoTransactionControllerTest {
    private static final String KEY = "portal-local-2026";
    @Autowired MockMvc mvc;

    private long createStudent() throws Exception {
        MvcResult result = mvc.perform(post("/api/v1/students").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"registrationNumber\":\"L1F26BSSE0099\",\"fullName\":\"Taimoor\","
                                + "\"programme\":\"BS Software Engineering\",\"semester\":1,"
                                + "\"email\":\"notx99@example.com\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return ((Number) com.jayway.jsonpath.JsonPath.read(
                result.getResponse().getContentAsString(), "$.id")).longValue();
    }

    private long createCourse() throws Exception {
        MvcResult result = mvc.perform(post("/api/v1/courses").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"CP199\",\"title\":\"Course CP199\",\"creditHours\":3,"
                                + "\"semester\":1,\"instructor\":\"Dr. Test\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return ((Number) com.jayway.jsonpath.JsonPath.read(
                result.getResponse().getContentAsString(), "$.id")).longValue();
    }

    @Test void fullFlowWithoutTestTransaction() throws Exception {
        long studentId = createStudent();
        long courseId = createCourse();
        MvcResult enrolResult = mvc.perform(post("/api/v1/enrolments").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":" + studentId + ",\"courseId\":" + courseId + ",\"semester\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentName").value("Taimoor"))
                .andExpect(jsonPath("$.courseCode").value("CP199"))
                .andReturn();
        long enrolmentId = ((Number) com.jayway.jsonpath.JsonPath.read(
                enrolResult.getResponse().getContentAsString(), "$.id")).longValue();

        // Marking attendance returns the record (not a 500) and the summary reflects it.
        mvc.perform(post("/api/v1/attendance").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"enrolmentId\":" + enrolmentId
                                + ",\"sessionDate\":\"2026-12-21\",\"status\":\"PRESENT\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentName").value("Taimoor"))
                .andExpect(jsonPath("$.courseCode").value("CP199"));

        // Grading returns the graded enrolment (not a 500).
        mvc.perform(post("/api/v1/enrolments/" + enrolmentId + "/grade").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"marks\":88}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.letterGrade").value("A"));

        // Listing enrolments and the timetable also map lazy associations.
        mvc.perform(get("/api/v1/enrolments?studentId=" + studentId).header("X-API-Key", KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseCode").value("CP199"));
        mvc.perform(post("/api/v1/timetable").header("X-API-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":" + courseId + ",\"dayOfWeek\":\"MONDAY\","
                                + "\"startTime\":\"09:00\",\"endTime\":\"10:00\",\"room\":\"Room Z\",\"semester\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.courseCode").value("CP199"));
        mvc.perform(get("/api/v1/timetable?semester=1").header("X-API-Key", KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseCode").value("CP199"));
    }
}
