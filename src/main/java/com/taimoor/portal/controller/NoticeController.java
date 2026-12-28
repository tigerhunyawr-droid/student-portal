package com.taimoor.portal.controller;

import com.taimoor.portal.dto.NoticeRequest;
import com.taimoor.portal.dto.NoticeResponse;
import com.taimoor.portal.model.NoticeCategory;
import com.taimoor.portal.service.NoticeService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notices")
public class NoticeController {
    private final NoticeService notices;

    public NoticeController(NoticeService notices) { this.notices = notices; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NoticeResponse create(@Valid @RequestBody NoticeRequest request) {
        return NoticeResponse.from(notices.create(request));
    }

    @GetMapping("/{id}")
    public NoticeResponse get(@PathVariable long id) {
        return NoticeResponse.from(notices.get(id));
    }

    /** Active notices (unexpired, pinned first). Pass ?active=false for all, or a category. */
    @GetMapping
    public List<NoticeResponse> list(@RequestParam(defaultValue = "true") boolean active,
                                     @RequestParam(required = false) NoticeCategory category) {
        if (category != null) {
            return notices.byCategory(category).stream().map(NoticeResponse::from).toList();
        }
        if (!active) {
            return notices.allNotices().stream().map(NoticeResponse::from).toList();
        }
        return notices.activeNotices().stream().map(NoticeResponse::from).toList();
    }

    @PutMapping("/{id}")
    public NoticeResponse update(@PathVariable long id, @Valid @RequestBody NoticeRequest request) {
        return NoticeResponse.from(notices.update(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        notices.delete(id);
    }
}
