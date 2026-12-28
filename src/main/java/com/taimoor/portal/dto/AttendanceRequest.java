package com.taimoor.portal.dto;

import com.taimoor.portal.model.AttendanceStatus;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record AttendanceRequest(
        @NotNull Long enrolmentId,
        @NotNull LocalDate sessionDate,
        @NotNull AttendanceStatus status) {
}
