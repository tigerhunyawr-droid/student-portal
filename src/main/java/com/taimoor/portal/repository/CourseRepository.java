package com.taimoor.portal.repository;

import com.taimoor.portal.model.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CourseRepository extends JpaRepository<Course, Long> {
    boolean existsByCode(String code);

    @Query("SELECT c FROM Course c WHERE "
            + "LOWER(c.title) LIKE LOWER(CONCAT('%', :q, '%')) "
            + "OR LOWER(c.code) LIKE LOWER(CONCAT('%', :q, '%')) "
            + "OR LOWER(c.instructor) LIKE LOWER(CONCAT('%', :q, '%'))")
    Page<Course> search(String q, Pageable pageable);

    Page<Course> findBySemester(int semester, Pageable pageable);
}
