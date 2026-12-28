package com.taimoor.portal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "notices")
public class Notice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 4000)
    private String body;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NoticeCategory category = NoticeCategory.GENERAL;

    @Column(nullable = false)
    private boolean pinned;

    /** Last day the notice is shown. Null means it never expires. */
    private LocalDate expiresAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Notice() {}

    public Notice(String title, String body, NoticeCategory category, boolean pinned, LocalDate expiresAt) {
        this.title = title;
        this.body = body;
        this.category = category;
        this.pinned = pinned;
        this.expiresAt = expiresAt;
    }

    /** A notice is active when it has no expiry date or its expiry date is today or later. */
    public boolean isActiveOn(LocalDate date) {
        return expiresAt == null || !expiresAt.isBefore(date);
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
    public NoticeCategory getCategory() { return category; }
    public void setCategory(NoticeCategory category) { this.category = category; }
    public boolean isPinned() { return pinned; }
    public void setPinned(boolean pinned) { this.pinned = pinned; }
    public LocalDate getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDate expiresAt) { this.expiresAt = expiresAt; }
    public Instant getCreatedAt() { return createdAt; }
}
