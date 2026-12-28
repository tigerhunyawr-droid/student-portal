package com.taimoor.portal.service;

import com.taimoor.portal.dto.TimetableSlotRequest;
import com.taimoor.portal.model.Course;
import com.taimoor.portal.model.Enrolment;
import com.taimoor.portal.model.EnrolmentStatus;
import com.taimoor.portal.model.TimetableSlot;
import com.taimoor.portal.repository.CourseRepository;
import com.taimoor.portal.repository.EnrolmentRepository;
import com.taimoor.portal.repository.TimetableRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TimetableService {
    private final TimetableRepository slots;
    private final CourseRepository courses;
    private final EnrolmentRepository enrolments;

    public TimetableService(TimetableRepository slots, CourseRepository courses,
                            EnrolmentRepository enrolments) {
        this.slots = slots;
        this.courses = courses;
        this.enrolments = enrolments;
    }

    /**
     * Add a weekly slot. Rejected when it overlaps another slot of the same course
     * on the same day, or the same room on the same day (two classes cannot share a room).
     */
    public TimetableSlot addSlot(TimetableSlotRequest request) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw new PortalException("endTime must be after startTime.");
        }
        Course course = courses.findById(request.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course " + request.courseId() + " not found."));
        TimetableSlot candidate = new TimetableSlot(course, request.dayOfWeek(), request.startTime(),
                request.endTime(), request.room(), request.semester());
        for (TimetableSlot existing : slots.findByDayOfWeek(request.dayOfWeek())) {
            if (!candidate.overlaps(existing)) {
                continue;
            }
            if (existing.getCourse().getId().equals(course.getId())) {
                throw new PortalException("Timetable clash: " + course.getCode()
                        + " already has a class on " + request.dayOfWeek()
                        + " " + existing.getStartTime() + "-" + existing.getEndTime() + ".");
            }
            if (request.room() != null && !request.room().isBlank()
                    && request.room().equalsIgnoreCase(existing.getRoom())) {
                throw new PortalException("Timetable clash: room " + request.room()
                        + " is already booked on " + request.dayOfWeek()
                        + " " + existing.getStartTime() + "-" + existing.getEndTime()
                        + " by " + existing.getCourse().getCode() + ".");
            }
        }
        TimetableSlot saved = slots.save(candidate);
        initialize(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<TimetableSlot> weeklySchedule(int semester) {
        List<TimetableSlot> slots = this.slots.findBySemesterOrderByDayOfWeekAscStartTimeAsc(semester);
        slots.forEach(TimetableService::initialize);
        return slots;
    }

    /** A student's own weekly schedule: slots of the courses they are enrolled in. */
    @Transactional(readOnly = true)
    public List<TimetableSlot> scheduleForStudent(long studentId, int semester) {
        List<Long> courseIds = enrolments.findByStudentIdAndSemester(studentId, semester).stream()
                .filter(e -> e.getStatus() == EnrolmentStatus.ENROLLED
                        || e.getStatus() == EnrolmentStatus.COMPLETED)
                .map(e -> e.getCourse().getId())
                .toList();
        List<TimetableSlot> result = new ArrayList<>();
        for (TimetableSlot slot : slots.findBySemesterOrderByDayOfWeekAscStartTimeAsc(semester)) {
            if (courseIds.contains(slot.getCourse().getId())) {
                initialize(slot);
                result.add(slot);
            }
        }
        return result;
    }

    /** Load the lazy slot -> course association while the session is open. */
    private static void initialize(TimetableSlot slot) {
        slot.getCourse().getCode();
        slot.getCourse().getTitle();
    }

    /** Overlapping slots among a student's enrolled courses (should be empty after addSlot checks). */
    @Transactional(readOnly = true)
    public List<String> conflictsForStudent(long studentId, int semester) {
        List<TimetableSlot> mine = scheduleForStudent(studentId, semester);
        List<String> conflicts = new ArrayList<>();
        for (int i = 0; i < mine.size(); i++) {
            for (int j = i + 1; j < mine.size(); j++) {
                if (mine.get(i).overlaps(mine.get(j))) {
                    conflicts.add(mine.get(i).getCourse().getCode() + " overlaps "
                            + mine.get(j).getCourse().getCode() + " on " + mine.get(i).getDayOfWeek()
                            + " " + mine.get(i).getStartTime() + "-" + mine.get(i).getEndTime());
                }
            }
        }
        return conflicts;
    }

    public void deleteSlot(long id) {
        slots.delete(slots.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Timetable slot " + id + " not found.")));
    }
}
