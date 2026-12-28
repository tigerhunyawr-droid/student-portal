package com.taimoor.portal.controller;

import com.taimoor.portal.dto.AttendanceRequest;
import com.taimoor.portal.dto.AttendanceResponse;
import com.taimoor.portal.dto.AttendanceSummaryResponse;
import com.taimoor.portal.service.AttendanceService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/attendance")
public class AttendanceController {
    private final AttendanceService attendance;

    public AttendanceController(AttendanceService attendance) { this.attendance = attendance; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AttendanceResponse mark(@Valid @RequestBody AttendanceRequest request) {
        return AttendanceResponse.from(attendance.mark(request));
    }

    @GetMapping("/enrolments/{enrolmentId}/summary")
    public AttendanceSummaryResponse summary(@PathVariable long enrolmentId) {
        return attendance.summaryForEnrolment(enrolmentId);
    }

    @GetMapping("/courses/{courseId}")
    public List<AttendanceSummaryResponse> forCourse(@PathVariable long courseId) {
        return attendance.summariesForCourse(courseId);
    }

    @GetMapping("/low")
    public List<AttendanceSummaryResponse> lowAttendance() {
        return attendance.lowAttendance();
    }
}
