package com.taimoor.portal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

@Entity
@Table(name = "courses")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Course code, e.g. CP101. Unique. */
    @NotBlank
    @Column(nullable = false, unique = true)
    private String code;

    @NotBlank
    @Column(nullable = false)
    private String title;

    @Min(1)
    @Max(6)
    @Column(nullable = false)
    private int creditHours;

    @Min(1)
    @Max(12)
    @Column(nullable = false)
    private int semester;

    private String instructor;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Course() {}

    public Course(String code, String title, int creditHours, int semester, String instructor) {
        this.code = code;
        this.title = title;
        this.creditHours = creditHours;
        this.semester = semester;
        this.instructor = instructor;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getCreditHours() { return creditHours; }
    public void setCreditHours(int creditHours) { this.creditHours = creditHours; }
    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }
    public String getInstructor() { return instructor; }
    public void setInstructor(String instructor) { this.instructor = instructor; }
    public Instant getCreatedAt() { return createdAt; }
}
