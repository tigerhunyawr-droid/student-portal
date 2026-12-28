package com.taimoor.portal.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record EnrolRequest(
        @NotNull Long studentId,
        @NotNull Long courseId,
        @Min(1) @Max(12) int semester) {
}
