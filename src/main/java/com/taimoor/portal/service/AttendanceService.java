package com.taimoor.portal.service;

import com.taimoor.portal.config.PortalProperties;
import com.taimoor.portal.dto.AttendanceRequest;
import com.taimoor.portal.dto.AttendanceSummaryResponse;
import com.taimoor.portal.model.AttendanceRecord;
import com.taimoor.portal.model.AttendanceStatus;
import com.taimoor.portal.model.Enrolment;
import com.taimoor.portal.repository.AttendanceRepository;
import com.taimoor.portal.repository.EnrolmentRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AttendanceService {
    private final AttendanceRepository attendance;
    private final EnrolmentRepository enrolments;
    private final PortalProperties properties;

    public AttendanceService(AttendanceRepository attendance, EnrolmentRepository enrolments,
                             PortalProperties properties) {
        this.attendance = attendance;
        this.enrolments = enrolments;
        this.properties = properties;
    }

    /** Mark (or re-mark) one session. Re-marking the same date updates the record. */
    public AttendanceRecord mark(AttendanceRequest request) {
        Enrolment enrolment = enrolments.findById(request.enrolmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Enrolment " + request.enrolmentId() + " not found."));
        if (request.sessionDate().isAfter(LocalDate.now())) {
            throw new PortalException("Cannot mark attendance for a future date.");
        }
        return attendance.findByEnrolmentIdAndSessionDate(enrolment.getId(), request.sessionDate())
                .map(existing -> {
                    existing.setStatus(request.status());
                    AttendanceRecord saved = attendance.save(existing);
                    initialize(saved);
                    return saved;
                })
                .orElseGet(() -> {
                    AttendanceRecord saved = attendance.save(
                            new AttendanceRecord(enrolment, request.sessionDate(), request.status()));
                    initialize(saved);
                    return saved;
                });
    }

    /** Load the lazy enrolment -> student/course associations while the session is open. */
    private static void initialize(AttendanceRecord record) {
        record.getEnrolment().getStudent().getFullName();
        record.getEnrolment().getCourse().getCode();
    }

    @Transactional(readOnly = true)
    public AttendanceSummaryResponse summaryForEnrolment(long enrolmentId) {
        Enrolment enrolment = enrolments.findById(enrolmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrolment " + enrolmentId + " not found."));
        List<AttendanceRecord> records = attendance.findByEnrolmentId(enrolmentId);
        return summarize(enrolment.getStudent().getId(), enrolment.getStudent().getFullName(),
                enrolment.getCourse().getId(), enrolment.getCourse().getCode(), records);
    }

    /** One summary per (student, course) pair, for a whole course or the whole portal. */
    @Transactional(readOnly = true)
    public List<AttendanceSummaryResponse> summariesForCourse(long courseId) {
        List<Enrolment> courseEnrolments = enrolments.findByCourseId(courseId);
        List<AttendanceSummaryResponse> result = new ArrayList<>();
        for (Enrolment enrolment : courseEnrolments) {
            result.add(summarize(enrolment.getStudent().getId(), enrolment.getStudent().getFullName(),
                    enrolment.getCourse().getId(), enrolment.getCourse().getCode(),
                    attendance.findByEnrolmentId(enrolment.getId())));
        }
        return result;
    }

    /** Every (student, course) pair whose attendance is below the configured threshold. */
    @Transactional(readOnly = true)
    public List<AttendanceSummaryResponse> lowAttendance() {
        Map<String, List<AttendanceRecord>> grouped = new LinkedHashMap<>();
        Map<String, Enrolment> enrolmentByKey = new LinkedHashMap<>();
        for (AttendanceRecord record : attendance.findAll()) {
            Enrolment enrolment = record.getEnrolment();
            String key = enrolment.getStudent().getId() + "-" + enrolment.getCourse().getId();
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(record);
            enrolmentByKey.putIfAbsent(key, enrolment);
        }
        List<AttendanceSummaryResponse> result = new ArrayList<>();
        for (Map.Entry<String, List<AttendanceRecord>> entry : grouped.entrySet()) {
            Enrolment enrolment = enrolmentByKey.get(entry.getKey());
            AttendanceSummaryResponse summary = summarize(enrolment.getStudent().getId(),
                    enrolment.getStudent().getFullName(), enrolment.getCourse().getId(),
                    enrolment.getCourse().getCode(), entry.getValue());
            if (summary.lowAttendance()) {
                result.add(summary);
            }
        }
        return result;
    }

    /** Attendance percentage: PRESENT sessions out of all recorded sessions. */
    public static double percentage(List<AttendanceRecord> records) {
        if (records.isEmpty()) {
            return 0.0;
        }
        long present = records.stream().filter(r -> r.getStatus() == AttendanceStatus.PRESENT).count();
        return Math.round(present * 10000.0 / records.size()) / 100.0;
    }

    private AttendanceSummaryResponse summarize(long studentId, String studentName, long courseId,
                                                String courseCode, List<AttendanceRecord> records) {
        long present = records.stream().filter(r -> r.getStatus() == AttendanceStatus.PRESENT).count();
        long absent = records.stream().filter(r -> r.getStatus() == AttendanceStatus.ABSENT).count();
        long leave = records.stream().filter(r -> r.getStatus() == AttendanceStatus.LEAVE).count();
        return AttendanceSummaryResponse.of(studentId, studentName, courseId, courseCode,
                present, absent, leave, properties.getLowAttendanceThreshold());
    }
}
