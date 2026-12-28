package com.taimoor.portal.dto;

import java.util.List;

public record AttendanceSummaryResponse(Long studentId, String studentName, Long courseId, String courseCode,
                                        long totalSessions, long present, long absent, long leave,
                                        double attendancePercentage, boolean lowAttendance) {
    public static AttendanceSummaryResponse of(long studentId, String studentName, long courseId,
                                               String courseCode, long present, long absent, long leave,
                                               double lowAttendanceThreshold) {
        long total = present + absent + leave;
        double percentage = total == 0 ? 0.0 : Math.round(present * 10000.0 / total) / 100.0;
        return new AttendanceSummaryResponse(studentId, studentName, courseId, courseCode,
                total, present, absent, leave, percentage, percentage < lowAttendanceThreshold);
    }
}
