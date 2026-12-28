package com.taimoor.portal.dto;

import com.taimoor.portal.model.Notice;
import com.taimoor.portal.model.NoticeCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record NoticeRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 4000) String body,
        NoticeCategory category,
        boolean pinned,
        LocalDate expiresAt) {
}
