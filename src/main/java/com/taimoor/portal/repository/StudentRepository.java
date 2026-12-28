package com.taimoor.portal.repository;

import com.taimoor.portal.model.Student;
import com.taimoor.portal.model.StudentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface StudentRepository extends JpaRepository<Student, Long> {
    boolean existsByRegistrationNumber(String registrationNumber);
    boolean existsByEmail(String email);

    @Query("SELECT s FROM Student s WHERE "
            + "LOWER(s.fullName) LIKE LOWER(CONCAT('%', :q, '%')) "
            + "OR LOWER(s.registrationNumber) LIKE LOWER(CONCAT('%', :q, '%')) "
            + "OR LOWER(s.programme) LIKE LOWER(CONCAT('%', :q, '%'))")
    Page<Student> search(String q, Pageable pageable);

    Page<Student> findByStatus(StudentStatus status, Pageable pageable);

    long countByStatus(StudentStatus status);
}
