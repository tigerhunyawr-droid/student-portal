package com.taimoor.portal.service;

import com.taimoor.portal.dto.StudentRequest;
import com.taimoor.portal.model.Student;
import com.taimoor.portal.model.StudentStatus;
import com.taimoor.portal.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudentService {
    private final StudentRepository students;

    public StudentService(StudentRepository students) { this.students = students; }

    public Student create(StudentRequest request) {
        if (students.existsByRegistrationNumber(request.registrationNumber())) {
            throw new PortalException("A student with registration number "
                    + request.registrationNumber() + " already exists.");
        }
        if (request.email() != null && !request.email().isBlank() && students.existsByEmail(request.email())) {
            throw new PortalException("A student with email " + request.email() + " already exists.");
        }
        return students.save(new Student(request.registrationNumber(), request.fullName(),
                request.programme(), request.semester(), request.email()));
    }

    @Transactional(readOnly = true)
    public Student get(long id) {
        return students.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student " + id + " not found."));
    }

    @Transactional(readOnly = true)
    public Page<Student> list(String query, StudentStatus status, Pageable pageable) {
        if (query != null && !query.isBlank()) {
            return students.search(query.trim(), pageable);
        }
        if (status != null) {
            return students.findByStatus(status, pageable);
        }
        return students.findAll(pageable);
    }

    public Student update(long id, StudentRequest request) {
        Student student = get(id);
        if (!student.getRegistrationNumber().equals(request.registrationNumber())
                && students.existsByRegistrationNumber(request.registrationNumber())) {
            throw new PortalException("A student with registration number "
                    + request.registrationNumber() + " already exists.");
        }
        if (request.email() != null && !request.email().isBlank()
                && !request.email().equals(student.getEmail())
                && students.existsByEmail(request.email())) {
            throw new PortalException("A student with email " + request.email() + " already exists.");
        }
        student.setRegistrationNumber(request.registrationNumber());
        student.setFullName(request.fullName());
        student.setProgramme(request.programme());
        student.setSemester(request.semester());
        student.setEmail(request.email());
        return students.save(student);
    }

    public Student setStatus(long id, StudentStatus status) {
        Student student = get(id);
        student.setStatus(status);
        return students.save(student);
    }

    public void delete(long id) {
        students.delete(get(id));
    }
}
