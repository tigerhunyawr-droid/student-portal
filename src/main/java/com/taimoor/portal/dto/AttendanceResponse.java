package com.taimoor.portal.dto;

import com.taimoor.portal.model.AttendanceRecord;
import com.taimoor.portal.model.AttendanceStatus;
import java.time.LocalDate;

public record AttendanceResponse(Long id, Long enrolmentId, Long studentId, String studentName,
                                 String courseCode, LocalDate sessionDate, AttendanceStatus status) {
    public static AttendanceResponse from(AttendanceRecord record) {
        return new AttendanceResponse(
                record.getId(),
                record.getEnrolment().getId(),
                record.getEnrolment().getStudent().getId(),
                record.getEnrolment().getStudent().getFullName(),
                record.getEnrolment().getCourse().getCode(),
                record.getSessionDate(),
                record.getStatus());
    }
}
