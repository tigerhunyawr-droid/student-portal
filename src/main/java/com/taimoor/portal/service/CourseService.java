package com.taimoor.portal.service;

import com.taimoor.portal.dto.CourseRequest;
import com.taimoor.portal.model.Course;
import com.taimoor.portal.repository.CourseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CourseService {
    private final CourseRepository courses;

    public CourseService(CourseRepository courses) { this.courses = courses; }

    public Course create(CourseRequest request) {
        if (courses.existsByCode(request.code())) {
            throw new PortalException("A course with code " + request.code() + " already exists.");
        }
        return courses.save(new Course(request.code(), request.title(), request.creditHours(),
                request.semester(), request.instructor()));
    }

    @Transactional(readOnly = true)
    public Course get(long id) {
        return courses.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course " + id + " not found."));
    }

    @Transactional(readOnly = true)
    public Page<Course> list(String query, Integer semester, Pageable pageable) {
        if (query != null && !query.isBlank()) {
            return courses.search(query.trim(), pageable);
        }
        if (semester != null) {
            return courses.findBySemester(semester, pageable);
        }
        return courses.findAll(pageable);
    }

    public Course update(long id, CourseRequest request) {
        Course course = get(id);
        if (!course.getCode().equals(request.code()) && courses.existsByCode(request.code())) {
            throw new PortalException("A course with code " + request.code() + " already exists.");
        }
        course.setCode(request.code());
        course.setTitle(request.title());
        course.setCreditHours(request.creditHours());
        course.setSemester(request.semester());
        course.setInstructor(request.instructor());
        return courses.save(course);
    }

    public void delete(long id) {
        courses.delete(get(id));
    }
}
