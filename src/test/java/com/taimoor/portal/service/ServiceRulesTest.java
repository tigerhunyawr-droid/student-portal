package com.taimoor.portal.service;

import com.taimoor.portal.dto.AttendanceRequest;
import com.taimoor.portal.dto.EnrolRequest;
import com.taimoor.portal.dto.TimetableSlotRequest;
import com.taimoor.portal.model.AttendanceStatus;
import com.taimoor.portal.model.Course;
import com.taimoor.portal.model.Enrolment;
import com.taimoor.portal.model.EnrolmentStatus;
import com.taimoor.portal.model.Student;
import com.taimoor.portal.model.StudentStatus;
import com.taimoor.portal.repository.CourseRepository;
import com.taimoor.portal.repository.EnrolmentRepository;
import com.taimoor.portal.repository.StudentRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class ServiceRulesTest {

    @Autowired EnrolmentService enrolments;
    @Autowired AttendanceService attendance;
    @Autowired TimetableService timetable;
    @Autowired StudentRepository students;
    @Autowired CourseRepository courses;
    @Autowired EnrolmentRepository enrolmentRepository;

    private int studentSeq = 0;

    private Student student() {
        studentSeq++;
        return students.save(new Student("L1F26BSSE00" + (10 + studentSeq), "Test Student " + studentSeq,
                "BS Software Engineering", 1, "student" + studentSeq + "@example.com"));
    }

    private Course course(String code, int credits) {
        return courses.save(new Course(code, "Course " + code, credits, 1, "Dr. Test"));
    }

    private Enrolment enrol(Student student, Course course) {
        return enrolments.enrol(new EnrolRequest(student.getId(), course.getId(), 1));
    }

    // --- Enrolment rules ---------------------------------------------------

    @Test void enrolSucceedsAndCountsCredits() {
        Student s = student();
        Course c = course("CP101", 3);
        Enrolment e = enrol(s, c);
        assertEquals(EnrolmentStatus.ENROLLED, e.getStatus());
        assertEquals(3, enrolments.currentCreditHours(s.getId(), 1));
    }

    @Test void duplicateEnrolmentIsRejected() {
        Student s = student();
        Course c = course("CP102", 3);
        enrol(s, c);
        assertThrows(PortalException.class, () -> enrol(s, c));
    }

    @Test void creditHourLimitIsEnforced() {
        Student s = student();
        for (int i = 0; i < 6; i++) {
            enrol(s, course("CP11" + i, 3)); // 6 x 3 = 18, exactly the limit
        }
        assertEquals(18, enrolments.currentCreditHours(s.getId(), 1));
        Course extra = course("CP120", 3);
        assertThrows(PortalException.class, () -> enrol(s, extra));
    }

    @Test void oneCreditOverTheLimitIsRejected() {
        Student s = student();
        for (int i = 0; i < 5; i++) {
            enrol(s, course("CP13" + i, 3)); // 15 credits
        }
        Course fourCredit = course("CP140", 4); // 15 + 4 = 19 > 18
        assertThrows(PortalException.class, () -> enrol(s, fourCredit));
    }

    @Test void droppingFreesCreditHours() {
        Student s = student();
        Enrolment e = enrol(s, course("CP150", 3));
        enrol(s, course("CP151", 3));
        enrol(s, course("CP152", 3));
        enrol(s, course("CP153", 3));
        enrol(s, course("CP154", 3));
        enrol(s, course("CP155", 3)); // 18 credits
        enrolments.drop(e.getId());
        assertEquals(15, enrolments.currentCreditHours(s.getId(), 1));
        enrol(s, course("CP156", 3)); // fits again
        assertEquals(18, enrolments.currentCreditHours(s.getId(), 1));
    }

    @Test void suspendedStudentCannotEnrol() {
        Student s = student();
        s.setStatus(StudentStatus.SUSPENDED);
        students.save(s);
        assertThrows(PortalException.class, () -> enrol(s, course("CP160", 3)));
    }

    @Test void recordGradeDerivesLetterAndCompletesEnrolment() {
        Student s = student();
        Enrolment e = enrol(s, course("CP170", 3));
        Enrolment graded = enrolments.recordGrade(e.getId(), 88.0);
        assertEquals("A", graded.getLetterGrade());
        assertEquals(88.0, graded.getMarks());
        assertEquals(com.taimoor.portal.model.EnrolmentStatus.COMPLETED, graded.getStatus());
    }

    @Test void gradeOnDroppedEnrolmentIsRejected() {
        Student s = student();
        Enrolment e = enrol(s, course("CP180", 3));
        enrolments.drop(e.getId());
        assertThrows(PortalException.class, () -> enrolments.recordGrade(e.getId(), 70.0));
    }

    @Test void academicRecordComputesCgpa() {
        Student s = student();
        Enrolment e1 = enrol(s, course("CP190", 3));
        Enrolment e2 = enrol(s, course("CP191", 3));
        enrolments.recordGrade(e1.getId(), 90.0); // A, 4.0
        enrolments.recordGrade(e2.getId(), 72.0); // B, 3.0
        var record = enrolments.academicRecord(s.getId());
        assertEquals(3.5, record.cgpa(), 0.001);
        assertEquals("Dean's List", record.standing());
        assertEquals(1, record.semesters().size());
        assertEquals(3.5, record.semesters().get(0).gpa(), 0.001);
    }

    @Test void academicRecordWithNoGradesIsZero() {
        Student s = student();
        enrol(s, course("CP192", 3));
        var record = enrolments.academicRecord(s.getId());
        assertEquals(0.0, record.cgpa(), 0.001);
        assertEquals("Probation", record.standing());
    }

    // --- Attendance rules --------------------------------------------------

    @Test void attendancePercentageCountsPresentOnly() {
        Student s = student();
        Enrolment e = enrol(s, course("CP200", 3));
        attendance.mark(new AttendanceRequest(e.getId(), LocalDate.of(2026, 12, 21), AttendanceStatus.PRESENT));
        attendance.mark(new AttendanceRequest(e.getId(), LocalDate.of(2026, 12, 22), AttendanceStatus.PRESENT));
        attendance.mark(new AttendanceRequest(e.getId(), LocalDate.of(2026, 12, 23), AttendanceStatus.PRESENT));
        attendance.mark(new AttendanceRequest(e.getId(), LocalDate.of(2026, 12, 24), AttendanceStatus.ABSENT));
        var summary = attendance.summaryForEnrolment(e.getId());
        assertEquals(75.0, summary.attendancePercentage(), 0.001);
        assertEquals(4, summary.totalSessions());
        assertEquals(3, summary.present());
        assertEquals(1, summary.absent());
        assertEquals(false, summary.lowAttendance());
    }

    @Test void noSessionsMeansZeroPercent() {
        Student s = student();
        Enrolment e = enrol(s, course("CP201", 3));
        var summary = attendance.summaryForEnrolment(e.getId());
        assertEquals(0.0, summary.attendancePercentage(), 0.001);
        assertEquals(0, summary.totalSessions());
    }

    @Test void lowAttendanceIsFlaggedBelow75() {
        Student s = student();
        Enrolment e = enrol(s, course("CP202", 3));
        attendance.mark(new AttendanceRequest(e.getId(), LocalDate.of(2026, 12, 21), AttendanceStatus.PRESENT));
        attendance.mark(new AttendanceRequest(e.getId(), LocalDate.of(2026, 12, 22), AttendanceStatus.ABSENT));
        attendance.mark(new AttendanceRequest(e.getId(), LocalDate.of(2026, 12, 23), AttendanceStatus.ABSENT));
        attendance.mark(new AttendanceRequest(e.getId(), LocalDate.of(2026, 12, 24), AttendanceStatus.ABSENT));
        var summary = attendance.summaryForEnrolment(e.getId());
        assertEquals(25.0, summary.attendancePercentage(), 0.001);
        assertTrue(summary.lowAttendance());
        assertEquals(1, attendance.lowAttendance().size());
    }

    @Test void remarkingSameDateUpdatesInsteadOfDuplicating() {
        Student s = student();
        Enrolment e = enrol(s, course("CP203", 3));
        attendance.mark(new AttendanceRequest(e.getId(), LocalDate.of(2026, 12, 21), AttendanceStatus.ABSENT));
        attendance.mark(new AttendanceRequest(e.getId(), LocalDate.of(2026, 12, 21), AttendanceStatus.PRESENT));
        var summary = attendance.summaryForEnrolment(e.getId());
        assertEquals(1, summary.totalSessions());
        assertEquals(100.0, summary.attendancePercentage(), 0.001);
    }

    @Test void futureAttendanceDateIsRejected() {
        Student s = student();
        Enrolment e = enrol(s, course("CP204", 3));
        assertThrows(PortalException.class, () -> attendance.mark(
                new AttendanceRequest(e.getId(), LocalDate.now().plusDays(5), AttendanceStatus.PRESENT)));
    }

    // --- Timetable rules ---------------------------------------------------

    @Test void overlappingSlotForSameCourseIsRejected() {
        Course c = course("CP210", 3);
        timetable.addSlot(new TimetableSlotRequest(c.getId(), DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(10, 0), "Room A", 1));
        assertThrows(PortalException.class, () -> timetable.addSlot(new TimetableSlotRequest(c.getId(),
                DayOfWeek.MONDAY, LocalTime.of(9, 30), LocalTime.of(10, 30), "Room B", 1)));
    }

    @Test void adjacentSlotsDoNotConflict() {
        Course c = course("CP211", 3);
        timetable.addSlot(new TimetableSlotRequest(c.getId(), DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(10, 0), "Room A", 1));
        var second = timetable.addSlot(new TimetableSlotRequest(c.getId(), DayOfWeek.MONDAY,
                LocalTime.of(10, 0), LocalTime.of(11, 0), "Room A", 1));
        assertTrue(second.getId() != null);
    }

    @Test void sameTimeDifferentDayIsFine() {
        Course c = course("CP212", 3);
        timetable.addSlot(new TimetableSlotRequest(c.getId(), DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(10, 0), "Room A", 1));
        var second = timetable.addSlot(new TimetableSlotRequest(c.getId(), DayOfWeek.TUESDAY,
                LocalTime.of(9, 0), LocalTime.of(10, 0), "Room A", 1));
        assertTrue(second.getId() != null);
    }

    @Test void sameRoomOverlapIsRejected() {
        Course c1 = course("CP213", 3);
        Course c2 = course("CP214", 3);
        timetable.addSlot(new TimetableSlotRequest(c1.getId(), DayOfWeek.WEDNESDAY,
                LocalTime.of(9, 0), LocalTime.of(10, 0), "Room A", 1));
        assertThrows(PortalException.class, () -> timetable.addSlot(new TimetableSlotRequest(c2.getId(),
                DayOfWeek.WEDNESDAY, LocalTime.of(9, 30), LocalTime.of(10, 30), "Room A", 1)));
    }

    @Test void endBeforeStartIsRejected() {
        Course c = course("CP215", 3);
        assertThrows(PortalException.class, () -> timetable.addSlot(new TimetableSlotRequest(c.getId(),
                DayOfWeek.THURSDAY, LocalTime.of(11, 0), LocalTime.of(10, 0), "Room A", 1)));
    }

    @Test void studentScheduleHasNoConflicts() {
        Student s = student();
        Course c1 = course("CP216", 3);
        Course c2 = course("CP217", 3);
        enrol(s, c1);
        enrol(s, c2);
        timetable.addSlot(new TimetableSlotRequest(c1.getId(), DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(10, 0), "Room A", 1));
        timetable.addSlot(new TimetableSlotRequest(c2.getId(), DayOfWeek.MONDAY,
                LocalTime.of(10, 0), LocalTime.of(11, 0), "Room B", 1));
        assertEquals(2, timetable.scheduleForStudent(s.getId(), 1).size());
        assertTrue(timetable.conflictsForStudent(s.getId(), 1).isEmpty());
    }
}
