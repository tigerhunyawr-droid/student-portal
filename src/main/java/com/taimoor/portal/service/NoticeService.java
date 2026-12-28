package com.taimoor.portal.service;

import com.taimoor.portal.dto.NoticeRequest;
import com.taimoor.portal.model.Notice;
import com.taimoor.portal.model.NoticeCategory;
import com.taimoor.portal.repository.NoticeRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class NoticeService {
    private final NoticeRepository notices;

    public NoticeService(NoticeRepository notices) { this.notices = notices; }

    public Notice create(NoticeRequest request) {
        NoticeCategory category = request.category() == null ? NoticeCategory.GENERAL : request.category();
        return notices.save(new Notice(request.title(), request.body(), category,
                request.pinned(), request.expiresAt()));
    }

    @Transactional(readOnly = true)
    public Notice get(long id) {
        return notices.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notice " + id + " not found."));
    }

    /** Active notices only: unexpired, pinned first, newest first. */
    @Transactional(readOnly = true)
    public List<Notice> activeNotices() {
        return notices.findByExpiresAtIsNullOrExpiresAtGreaterThanEqualOrderByPinnedDescCreatedAtDesc(
                LocalDate.now());
    }

    @Transactional(readOnly = true)
    public List<Notice> allNotices() {
        return notices.findAll();
    }

    @Transactional(readOnly = true)
    public List<Notice> byCategory(NoticeCategory category) {
        return notices.findByCategory(category);
    }

    public Notice update(long id, NoticeRequest request) {
        Notice notice = get(id);
        notice.setTitle(request.title());
        notice.setBody(request.body());
        notice.setCategory(request.category() == null ? NoticeCategory.GENERAL : request.category());
        notice.setPinned(request.pinned());
        notice.setExpiresAt(request.expiresAt());
        return notices.save(notice);
    }

    public void delete(long id) {
        notices.delete(get(id));
    }
}
