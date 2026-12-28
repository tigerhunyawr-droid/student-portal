package com.taimoor.portal.dto;

import com.taimoor.portal.model.TimetableSlot;
import java.time.DayOfWeek;
import java.time.LocalTime;

public record TimetableSlotResponse(Long id, Long courseId, String courseCode, String courseTitle,
                                    DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime,
                                    String room, int semester) {
    public static TimetableSlotResponse from(TimetableSlot slot) {
        return new TimetableSlotResponse(slot.getId(), slot.getCourse().getId(), slot.getCourse().getCode(),
                slot.getCourse().getTitle(), slot.getDayOfWeek(), slot.getStartTime(), slot.getEndTime(),
                slot.getRoom(), slot.getSemester());
    }
}
