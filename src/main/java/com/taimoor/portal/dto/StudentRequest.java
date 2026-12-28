package com.taimoor.portal.dto;

import com.taimoor.portal.model.Student;
import com.taimoor.portal.model.StudentStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record StudentRequest(
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9]{6,20}$",
                message = "registrationNumber must be 6-20 letters or digits, e.g. L1F26BSSE0030")
        String registrationNumber,
        @NotBlank @Size(max = 120) String fullName,
        @NotBlank @Size(max = 120) String programme,
        @Min(1) @Max(12) int semester,
        @Email @Size(max = 160) String email) {
}
