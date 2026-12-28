package com.taimoor.portal.controller;

import com.taimoor.portal.dto.PageResponse;
import com.taimoor.portal.dto.StudentRequest;
import com.taimoor.portal.dto.StudentResponse;
import com.taimoor.portal.model.StudentStatus;
import com.taimoor.portal.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/students")
public class StudentController {
    private final StudentService students;

    public StudentController(StudentService students) { this.students = students; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse create(@Valid @RequestBody StudentRequest request) {
        return StudentResponse.from(students.create(request));
    }

    @GetMapping("/{id}")
    public StudentResponse get(@PathVariable long id) {
        return StudentResponse.from(students.get(id));
    }

    @GetMapping
    public PageResponse<StudentResponse> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) StudentStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        return PageResponse.from(students.list(q, status, pageable).map(StudentResponse::from));
    }

    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable long id, @Valid @RequestBody StudentRequest request) {
        return StudentResponse.from(students.update(id, request));
    }

    @PatchMapping("/{id}/status")
    public StudentResponse setStatus(@PathVariable long id, @RequestBody StatusRequest request) {
        return StudentResponse.from(students.setStatus(id, request.status()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        students.delete(id);
    }

    public record StatusRequest(StudentStatus status) {}
}
