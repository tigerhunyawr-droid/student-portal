package com.taimoor.portal.dto;

import com.taimoor.portal.model.Course;
import java.time.Instant;

public record CourseResponse(Long id, String code, String title, int creditHours, int semester,
                             String instructor, Instant createdAt) {
    public static CourseResponse from(Course course) {
        return new CourseResponse(course.getId(), course.getCode(), course.getTitle(),
                course.getCreditHours(), course.getSemester(), course.getInstructor(),
                course.getCreatedAt());
    }
}
