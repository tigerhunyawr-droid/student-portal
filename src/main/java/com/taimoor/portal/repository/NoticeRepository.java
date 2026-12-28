package com.taimoor.portal.repository;

import com.taimoor.portal.model.Notice;
import com.taimoor.portal.model.NoticeCategory;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoticeRepository extends JpaRepository<Notice, Long> {
    List<Notice> findByCategory(NoticeCategory category);

    /** Active notices: no expiry, or expiry today or later. Pinned first, newest first. */
    List<Notice> findByExpiresAtIsNullOrExpiresAtGreaterThanEqualOrderByPinnedDescCreatedAtDesc(LocalDate today);
}
