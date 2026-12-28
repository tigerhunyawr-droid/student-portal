package com.taimoor.portal.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CourseRequest(
        @NotBlank @Size(max = 20) String code,
        @NotBlank @Size(max = 200) String title,
        @Min(1) @Max(6) int creditHours,
        @Min(1) @Max(12) int semester,
        @Size(max = 120) String instructor) {
}
