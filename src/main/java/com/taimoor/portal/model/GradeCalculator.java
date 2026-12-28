package com.taimoor.portal.model;

import java.util.List;
import java.util.Map;

/**
 * Pure grade-point logic, kept free of Spring so it is trivially unit-testable.
 *
 * <p>Letter grades and their grade points follow the standard 4.0 scale used by
 * the university: A = 4.0, A- = 3.67, B+ = 3.33, B = 3.0, B- = 2.67,
 * C+ = 2.33, C = 2.0, F = 0. Marks map to letters on fixed boundaries
 * (85+ A, 80+ A-, 75+ B+, 70+ B, 65+ B-, 60+ C+, 50+ C, below 50 F).
 */
public final class GradeCalculator {

    public static final Map<String, Double> GRADE_POINTS = Map.of(
            "A", 4.0,
            "A-", 3.67,
            "B+", 3.33,
            "B", 3.0,
            "B-", 2.67,
            "C+", 2.33,
            "C", 2.0,
            "F", 0.0);

    private GradeCalculator() {}

    public static double gradePointsFor(String letterGrade) {
        Double points = GRADE_POINTS.get(letterGrade);
        if (points == null) {
            throw new IllegalArgumentException("Unknown letter grade: " + letterGrade);
        }
        return points;
    }

    /** Letter grade for marks out of 100. */
    public static String letterForMarks(double marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100, got " + marks);
        }
        if (marks >= 85) return "A";
        if (marks >= 80) return "A-";
        if (marks >= 75) return "B+";
        if (marks >= 70) return "B";
        if (marks >= 65) return "B-";
        if (marks >= 60) return "C+";
        if (marks >= 50) return "C";
        return "F";
    }

    /**
     * Credit-weighted GPA over graded enrolments. Each entry is a pair of
     * (credit hours, letter grade). Returns 0.0 when nothing is graded yet.
     */
    public static double weightedGpa(List<GradeEntry> graded) {
        double totalPoints = 0.0;
        int totalCredits = 0;
        for (GradeEntry entry : graded) {
            totalPoints += gradePointsFor(entry.letterGrade()) * entry.creditHours();
            totalCredits += entry.creditHours();
        }
        if (totalCredits == 0) {
            return 0.0;
        }
        return round2(totalPoints / totalCredits);
    }

    /** Academic standing from a cumulative CGPA. */
    public static String standingFor(double cgpa) {
        if (cgpa >= 3.5) return "Dean's List";
        if (cgpa >= 3.0) return "Good Standing";
        if (cgpa >= 2.0) return "Satisfactory";
        return "Probation";
    }

    public static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public record GradeEntry(int creditHours, String letterGrade) {}
}
