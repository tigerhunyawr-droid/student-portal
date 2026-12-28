package com.taimoor.portal.repository;

import com.taimoor.portal.model.TimetableSlot;
import java.time.DayOfWeek;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TimetableRepository extends JpaRepository<TimetableSlot, Long> {
    List<TimetableSlot> findBySemesterOrderByDayOfWeekAscStartTimeAsc(int semester);

    List<TimetableSlot> findByCourseId(long courseId);

    List<TimetableSlot> findByDayOfWeek(DayOfWeek dayOfWeek);
}
