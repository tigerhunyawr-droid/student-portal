package com.taimoor.portal.dto;

import com.taimoor.portal.model.Enrolment;
import com.taimoor.portal.model.EnrolmentStatus;

public record EnrolmentResponse(Long id, Long studentId, String studentName, String registrationNumber,
                                Long courseId, String courseCode, String courseTitle, int creditHours,
                                int semester, EnrolmentStatus status, Double marks, String letterGrade,
                                Double gradePoints) {
    public static EnrolmentResponse from(Enrolment enrolment) {
        return new EnrolmentResponse(
                enrolment.getId(),
                enrolment.getStudent().getId(),
                enrolment.getStudent().getFullName(),
                enrolment.getStudent().getRegistrationNumber(),
                enrolment.getCourse().getId(),
                enrolment.getCourse().getCode(),
                enrolment.getCourse().getTitle(),
                enrolment.getCourse().getCreditHours(),
                enrolment.getSemester(),
                enrolment.getStatus(),
                enrolment.getMarks(),
                enrolment.getLetterGrade(),
                enrolment.gradePoints());
    }
}
