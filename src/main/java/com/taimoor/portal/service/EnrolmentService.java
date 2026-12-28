package com.taimoor.portal.service;

import com.taimoor.portal.config.PortalProperties;
import com.taimoor.portal.dto.AcademicRecordResponse;
import com.taimoor.portal.dto.EnrolRequest;
import com.taimoor.portal.model.Course;
import com.taimoor.portal.model.Enrolment;
import com.taimoor.portal.model.EnrolmentStatus;
import com.taimoor.portal.model.GradeCalculator;
import com.taimoor.portal.model.Student;
import com.taimoor.portal.model.StudentStatus;
import com.taimoor.portal.repository.CourseRepository;
import com.taimoor.portal.repository.EnrolmentRepository;
import com.taimoor.portal.repository.StudentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EnrolmentService {
    private final EnrolmentRepository enrolments;
    private final StudentRepository students;
    private final CourseRepository courses;
    private final PortalProperties properties;

    public EnrolmentService(EnrolmentRepository enrolments, StudentRepository students,
                            CourseRepository courses, PortalProperties properties) {
        this.enrolments = enrolments;
        this.students = students;
        this.courses = courses;
        this.properties = properties;
    }

    /** Enrol a student in a course, enforcing no duplicates and the credit-hour cap. */
    public Enrolment enrol(EnrolRequest request) {
        Student student = students.findById(request.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student " + request.studentId() + " not found."));
        Course course = courses.findById(request.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course " + request.courseId() + " not found."));
        if (student.getStatus() != StudentStatus.ACTIVE) {
            throw new PortalException("Only ACTIVE students can enrol; student is " + student.getStatus() + ".");
        }
        if (enrolments.existsByStudentIdAndCourseIdAndSemesterAndStatus(
                student.getId(), course.getId(), request.semester(), EnrolmentStatus.ENROLLED)) {
            throw new PortalException("Student " + student.getRegistrationNumber()
                    + " is already enrolled in " + course.getCode() + " for semester " + request.semester() + ".");
        }
        int currentCredits = currentCreditHours(student.getId(), request.semester());
        int maxCredits = properties.getMaxCreditHoursPerSemester();
        if (currentCredits + course.getCreditHours() > maxCredits) {
            throw new PortalException("Enrolling in " + course.getCode() + " would take semester "
                    + request.semester() + " to " + (currentCredits + course.getCreditHours())
                    + " credit hours, above the limit of " + maxCredits + ".");
        }
        Enrolment saved = enrolments.save(new Enrolment(student, course, request.semester()));
        initialize(saved);
        return saved;
    }

    /** Active (ENROLLED) credit hours for a student in a semester. */
    @Transactional(readOnly = true)
    public int currentCreditHours(long studentId, int semester) {
        return enrolments.findByStudentIdAndSemester(studentId, semester).stream()
                .filter(e -> e.getStatus() == EnrolmentStatus.ENROLLED)
                .mapToInt(e -> e.getCourse().getCreditHours())
                .sum();
    }

    @Transactional(readOnly = true)
    public Enrolment get(long id) {
        Enrolment enrolment = enrolments.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrolment " + id + " not found."));
        initialize(enrolment);
        return enrolment;
    }

    @Transactional(readOnly = true)
    public List<Enrolment> listForStudent(long studentId) {
        students.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student " + studentId + " not found."));
        List<Enrolment> result = enrolments.findByStudentId(studentId);
        result.forEach(EnrolmentService::initialize);
        return result;
    }

    @Transactional(readOnly = true)
    public List<Enrolment> listForCourse(long courseId) {
        courses.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course " + courseId + " not found."));
        List<Enrolment> result = enrolments.findByCourseId(courseId);
        result.forEach(EnrolmentService::initialize);
        return result;
    }

    /**
     * The student and course associations are LAZY. The controller maps the
     * enrolment to its response DTO after this transaction has ended, so the
     * associations the DTO reads must be loaded here, while the session is open.
     * Without this, the live app returns 500 (LazyInitializationException) even
     * though the write itself succeeded.
     */
    private static void initialize(Enrolment enrolment) {
        enrolment.getStudent().getFullName();
        enrolment.getStudent().getRegistrationNumber();
        enrolment.getCourse().getCode();
        enrolment.getCourse().getTitle();
        enrolment.getCourse().getCreditHours();
    }

    /** Record marks for an enrolment; the letter grade is derived, never typed in by hand. */
    public Enrolment recordGrade(long enrolmentId, double marks) {
        Enrolment enrolment = get(enrolmentId);
        if (enrolment.getStatus() == EnrolmentStatus.DROPPED
                || enrolment.getStatus() == EnrolmentStatus.WITHDRAWN) {
            throw new PortalException("Cannot grade a " + enrolment.getStatus() + " enrolment.");
        }
        String letter = GradeCalculator.letterForMarks(marks);
        enrolment.setMarks(marks);
        enrolment.setLetterGrade(letter);
        enrolment.setStatus(EnrolmentStatus.COMPLETED);
        Enrolment saved = enrolments.save(enrolment);
        initialize(saved);
        return saved;
    }

    public Enrolment drop(long enrolmentId) {
        Enrolment enrolment = get(enrolmentId);
        if (enrolment.getStatus() != EnrolmentStatus.ENROLLED) {
            throw new PortalException("Only an ENROLLED enrolment can be dropped; it is "
                    + enrolment.getStatus() + ".");
        }
        enrolment.setStatus(EnrolmentStatus.DROPPED);
        Enrolment saved = enrolments.save(enrolment);
        initialize(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public AcademicRecordResponse academicRecord(long studentId) {
        Student student = students.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student " + studentId + " not found."));
        return AcademicRecordResponse.of(student.getId(), student.getFullName(),
                student.getRegistrationNumber(), enrolments.findByStudentId(studentId));
    }
}
