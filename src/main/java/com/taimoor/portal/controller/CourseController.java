package com.taimoor.portal.controller;

import com.taimoor.portal.dto.CourseRequest;
import com.taimoor.portal.dto.CourseResponse;
import com.taimoor.portal.dto.PageResponse;
import com.taimoor.portal.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/courses")
public class CourseController {
    private final CourseService courses;

    public CourseController(CourseService courses) { this.courses = courses; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponse create(@Valid @RequestBody CourseRequest request) {
        return CourseResponse.from(courses.create(request));
    }

    @GetMapping("/{id}")
    public CourseResponse get(@PathVariable long id) {
        return CourseResponse.from(courses.get(id));
    }

    @GetMapping
    public PageResponse<CourseResponse> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Integer semester,
            @PageableDefault(size = 20) Pageable pageable) {
        return PageResponse.from(courses.list(q, semester, pageable).map(CourseResponse::from));
    }

    @PutMapping("/{id}")
    public CourseResponse update(@PathVariable long id, @Valid @RequestBody CourseRequest request) {
        return CourseResponse.from(courses.update(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        courses.delete(id);
    }
}
