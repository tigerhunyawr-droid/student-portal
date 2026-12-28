package com.taimoor.portal.repository;

import com.taimoor.portal.model.Course;
import com.taimoor.portal.model.Student;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class StudentAndCourseRepositoryTest {
    @Autowired StudentRepository students;
    @Autowired CourseRepository courses;

    @Test void searchMatchesNameRegistrationNumberAndProgramme() {
        students.save(new Student("L1F26BSSE0030", "Taimoor", "BS Software Engineering", 1, "a@example.com"));
        students.save(new Student("L1F26BSSE0041", "Anas", "BS Computer Science", 1, "b@example.com"));
        assertEquals(1, students.search("taimoor", PageRequest.of(0, 10)).getTotalElements());
        assertEquals(1, students.search("0041", PageRequest.of(0, 10)).getTotalElements());
        assertEquals(1, students.search("COMPUTER SCIENCE", PageRequest.of(0, 10)).getTotalElements());
        assertEquals(0, students.search("no-such-student", PageRequest.of(0, 10)).getTotalElements());
    }

    @Test void existsByRegistrationNumberDetectsDuplicates() {
        students.save(new Student("L1F26BSSE0030", "Taimoor", "BS Software Engineering", 1, "a@example.com"));
        assertTrue(students.existsByRegistrationNumber("L1F26BSSE0030"));
    }

    @Test void courseSearchAndSemesterFilterWork() {
        courses.save(new Course("CP101", "Introduction to Computing", 3, 1, "Usman Akbar"));
        courses.save(new Course("GE102", "Basic Electronics", 3, 1, "Misha"));
        assertEquals(1, courses.search("computing", PageRequest.of(0, 10)).getTotalElements());
        assertEquals(1, courses.search("MISHA", PageRequest.of(0, 10)).getTotalElements());
        assertEquals(2, courses.findBySemester(1, PageRequest.of(0, 10)).getTotalElements());
        assertEquals(0, courses.findBySemester(2, PageRequest.of(0, 10)).getTotalElements());
    }
}
