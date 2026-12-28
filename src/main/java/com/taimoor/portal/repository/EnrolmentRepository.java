package com.taimoor.portal.repository;

import com.taimoor.portal.model.Enrolment;
import com.taimoor.portal.model.EnrolmentStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface EnrolmentRepository extends JpaRepository<Enrolment, Long> {
    boolean existsByStudentIdAndCourseIdAndSemesterAndStatus(
            long studentId, long courseId, int semester, EnrolmentStatus status);

    List<Enrolment> findByStudentId(long studentId);

    List<Enrolment> findByStudentIdAndSemester(long studentId, int semester);

    List<Enrolment> findByCourseId(long courseId);

    List<Enrolment> findByStudentIdAndStatus(long studentId, EnrolmentStatus status);

    @Query("SELECT e.semester, COUNT(e) FROM Enrolment e "
            + "WHERE e.status = com.taimoor.portal.model.EnrolmentStatus.ENROLLED "
            + "GROUP BY e.semester ORDER BY e.semester")
    List<Object[]> countActiveBySemester();

    long countByStatus(EnrolmentStatus status);
}
