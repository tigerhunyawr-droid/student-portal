package com.taimoor.portal.dto;

import com.taimoor.portal.model.Notice;
import com.taimoor.portal.model.NoticeCategory;
import java.time.Instant;
import java.time.LocalDate;

public record NoticeResponse(Long id, String title, String body, NoticeCategory category,
                             boolean pinned, LocalDate expiresAt, Instant createdAt) {
    public static NoticeResponse from(Notice notice) {
        return new NoticeResponse(notice.getId(), notice.getTitle(), notice.getBody(),
                notice.getCategory(), notice.isPinned(), notice.getExpiresAt(), notice.getCreatedAt());
    }
}
