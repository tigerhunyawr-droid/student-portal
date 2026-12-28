package com.taimoor.portal.dto;

import com.taimoor.portal.model.Student;
import com.taimoor.portal.model.StudentStatus;
import java.time.Instant;

public record StudentResponse(Long id, String registrationNumber, String fullName, String programme,
                              int semester, StudentStatus status, String email, Instant createdAt) {
    public static StudentResponse from(Student student) {
        return new StudentResponse(student.getId(), student.getRegistrationNumber(), student.getFullName(),
                student.getProgramme(), student.getSemester(), student.getStatus(),
                student.getEmail(), student.getCreatedAt());
    }
}
