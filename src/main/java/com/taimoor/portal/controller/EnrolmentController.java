package com.taimoor.portal.controller;

import com.taimoor.portal.dto.AcademicRecordResponse;
import com.taimoor.portal.dto.EnrolRequest;
import com.taimoor.portal.dto.EnrolmentResponse;
import com.taimoor.portal.dto.GradeRequest;
import com.taimoor.portal.service.EnrolmentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/enrolments")
public class EnrolmentController {
    private final EnrolmentService enrolments;

    public EnrolmentController(EnrolmentService enrolments) { this.enrolments = enrolments; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnrolmentResponse enrol(@Valid @RequestBody EnrolRequest request) {
        return EnrolmentResponse.from(enrolments.enrol(request));
    }

    @GetMapping("/{id}")
    public EnrolmentResponse get(@PathVariable long id) {
        return EnrolmentResponse.from(enrolments.get(id));
    }

    @GetMapping
    public List<EnrolmentResponse> list(@RequestParam(required = false) Long studentId,
                                        @RequestParam(required = false) Long courseId) {
        if (studentId != null) {
            return enrolments.listForStudent(studentId).stream().map(EnrolmentResponse::from).toList();
        }
        if (courseId != null) {
            return enrolments.listForCourse(courseId).stream().map(EnrolmentResponse::from).toList();
        }
        throw new com.taimoor.portal.service.PortalException(
                "Pass studentId or courseId to list enrolments.");
    }

    @PostMapping("/{id}/grade")
    public EnrolmentResponse recordGrade(@PathVariable long id, @Valid @RequestBody GradeRequest request) {
        return EnrolmentResponse.from(enrolments.recordGrade(id, request.marks()));
    }

    @PostMapping("/{id}/drop")
    public EnrolmentResponse drop(@PathVariable long id) {
        return EnrolmentResponse.from(enrolments.drop(id));
    }

    /** Semester GPAs, cumulative CGPA and academic standing for one student. */
    @GetMapping("/students/{studentId}/academic-record")
    public AcademicRecordResponse academicRecord(@PathVariable long studentId) {
        return enrolments.academicRecord(studentId);
    }
}
