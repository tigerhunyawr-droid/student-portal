package com.taimoor.portal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

@Entity
@Table(name = "enrolments",
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "course_id", "semester"}))
public class Enrolment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false)
    private int semester;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EnrolmentStatus status = EnrolmentStatus.ENROLLED;

    /** Marks out of 100, set when the course is graded. Null until graded. */
    private Double marks;

    /** Letter grade derived from marks (A, A-, B+, B, B-, C+, C, F). Null until graded. */
    private String letterGrade;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Enrolment() {}

    public Enrolment(Student student, Course course, int semester) {
        this.student = student;
        this.course = course;
        this.semester = semester;
    }

    /** Grade points for this enrolment, or null when not graded yet. */
    public Double gradePoints() {
        if (letterGrade == null) {
            return null;
        }
        return GradeCalculator.gradePointsFor(letterGrade);
    }

    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public Course getCourse() { return course; }
    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }
    public EnrolmentStatus getStatus() { return status; }
    public void setStatus(EnrolmentStatus status) { this.status = status; }
    public Double getMarks() { return marks; }
    public void setMarks(Double marks) { this.marks = marks; }
    public String getLetterGrade() { return letterGrade; }
    public void setLetterGrade(String letterGrade) { this.letterGrade = letterGrade; }
    public Instant getCreatedAt() { return createdAt; }
}
