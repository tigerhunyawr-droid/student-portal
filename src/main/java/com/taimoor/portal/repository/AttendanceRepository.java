package com.taimoor.portal.repository;

import com.taimoor.portal.model.AttendanceRecord;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRepository extends JpaRepository<AttendanceRecord, Long> {
    Optional<AttendanceRecord> findByEnrolmentIdAndSessionDate(long enrolmentId, LocalDate sessionDate);

    List<AttendanceRecord> findByEnrolmentId(long enrolmentId);

    List<AttendanceRecord> findByEnrolmentStudentId(long studentId);
}
