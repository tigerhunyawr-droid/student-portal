package com.taimoor.portal.service;

import com.taimoor.portal.config.PortalProperties;
import com.taimoor.portal.dto.AttendanceSummaryResponse;
import com.taimoor.portal.dto.NoticeResponse;
import com.taimoor.portal.model.Enrolment;
import com.taimoor.portal.model.EnrolmentStatus;
import com.taimoor.portal.model.GradeCalculator;
import com.taimoor.portal.model.StudentStatus;
import com.taimoor.portal.repository.CourseRepository;
import com.taimoor.portal.repository.EnrolmentRepository;
import com.taimoor.portal.repository.NoticeRepository;
import com.taimoor.portal.repository.StudentRepository;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AdminService {
    private final StudentRepository students;
    private final CourseRepository courses;
    private final EnrolmentRepository enrolments;
    private final NoticeRepository notices;
    private final AttendanceService attendance;
    private final PortalProperties properties;

    public AdminService(StudentRepository students, CourseRepository courses,
                        EnrolmentRepository enrolments, NoticeRepository notices,
                        AttendanceService attendance, PortalProperties properties) {
        this.students = students;
        this.courses = courses;
        this.enrolments = enrolments;
        this.notices = notices;
        this.attendance = attendance;
        this.properties = properties;
    }

    public Map<String, Object> dashboard() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalStudents", students.count());
        stats.put("activeStudents", students.countByStatus(StudentStatus.ACTIVE));
        stats.put("totalCourses", courses.count());
        stats.put("activeEnrolments", enrolments.countByStatus(EnrolmentStatus.ENROLLED));
        stats.put("averageCgpa", averageCgpa());
        stats.put("lowAttendanceStudents", attendance.lowAttendance().size());
        stats.put("lowAttendanceThreshold", properties.getLowAttendanceThreshold());
        stats.put("maxCreditHoursPerSemester", properties.getMaxCreditHoursPerSemester());
        Map<Integer, Long> perSemester = new LinkedHashMap<>();
        for (Object[] row : enrolments.countActiveBySemester()) {
            perSemester.put((Integer) row[0], (Long) row[1]);
        }
        stats.put("enrolmentsPerSemester", perSemester);
        List<NoticeResponse> upcoming = notices
                .findByExpiresAtIsNullOrExpiresAtGreaterThanEqualOrderByPinnedDescCreatedAtDesc(LocalDate.now())
                .stream().map(NoticeResponse::from).toList();
        stats.put("activeNotices", upcoming);
        return stats;
    }

    /** Mean CGPA across students who have at least one grade. 0.0 when nobody is graded yet. */
    public double averageCgpa() {
        List<Enrolment> graded = enrolments.findAll().stream()
                .filter(e -> e.getLetterGrade() != null)
                .toList();
        if (graded.isEmpty()) {
            return 0.0;
        }
        Map<Long, List<GradeCalculator.GradeEntry>> byStudent = new LinkedHashMap<>();
        for (Enrolment enrolment : graded) {
            byStudent.computeIfAbsent(enrolment.getStudent().getId(), k -> new java.util.ArrayList<>())
                    .add(new GradeCalculator.GradeEntry(
                            enrolment.getCourse().getCreditHours(), enrolment.getLetterGrade()));
        }
        double total = 0.0;
        for (List<GradeCalculator.GradeEntry> entries : byStudent.values()) {
            total += GradeCalculator.weightedGpa(entries);
        }
        return GradeCalculator.round2(total / byStudent.size());
    }

    public List<AttendanceSummaryResponse> lowAttendanceStudents() {
        return attendance.lowAttendance();
    }
}
