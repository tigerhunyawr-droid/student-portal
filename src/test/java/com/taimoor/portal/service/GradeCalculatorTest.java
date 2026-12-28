package com.taimoor.portal.service;

import com.taimoor.portal.model.GradeCalculator;
import com.taimoor.portal.model.GradeCalculator.GradeEntry;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GradeCalculatorTest {

    @Test void letterGradeBoundaries() {
        assertEquals("A", GradeCalculator.letterForMarks(100));
        assertEquals("A", GradeCalculator.letterForMarks(85));
        assertEquals("A-", GradeCalculator.letterForMarks(84.9));
        assertEquals("A-", GradeCalculator.letterForMarks(80));
        assertEquals("B+", GradeCalculator.letterForMarks(79.9));
        assertEquals("B+", GradeCalculator.letterForMarks(75));
        assertEquals("B", GradeCalculator.letterForMarks(70));
        assertEquals("B-", GradeCalculator.letterForMarks(65));
        assertEquals("C+", GradeCalculator.letterForMarks(60));
        assertEquals("C", GradeCalculator.letterForMarks(50));
        assertEquals("F", GradeCalculator.letterForMarks(49.9));
        assertEquals("F", GradeCalculator.letterForMarks(0));
    }

    @Test void gradePointsMapping() {
        assertEquals(4.0, GradeCalculator.gradePointsFor("A"));
        assertEquals(3.67, GradeCalculator.gradePointsFor("A-"));
        assertEquals(3.33, GradeCalculator.gradePointsFor("B+"));
        assertEquals(3.0, GradeCalculator.gradePointsFor("B"));
        assertEquals(2.67, GradeCalculator.gradePointsFor("B-"));
        assertEquals(2.33, GradeCalculator.gradePointsFor("C+"));
        assertEquals(2.0, GradeCalculator.gradePointsFor("C"));
        assertEquals(0.0, GradeCalculator.gradePointsFor("F"));
    }

    @Test void unknownLetterGradeThrows() {
        assertThrows(IllegalArgumentException.class, () -> GradeCalculator.gradePointsFor("D"));
    }

    @Test void marksOutside0To100Throw() {
        assertThrows(IllegalArgumentException.class, () -> GradeCalculator.letterForMarks(-1));
        assertThrows(IllegalArgumentException.class, () -> GradeCalculator.letterForMarks(100.1));
    }

    @Test void weightedGpaIsCreditWeighted() {
        // A in a 4-credit course + C in a 2-credit course: (16 + 4) / 6 = 3.33
        double gpa = GradeCalculator.weightedGpa(List.of(
                new GradeEntry(4, "A"), new GradeEntry(2, "C")));
        assertEquals(3.33, gpa, 0.001);
    }

    @Test void equalCreditsAverageSimply() {
        // A (3cr) + B (3cr) = (12 + 9) / 6 = 3.5
        assertEquals(3.5, GradeCalculator.weightedGpa(List.of(
                new GradeEntry(3, "A"), new GradeEntry(3, "B"))), 0.001);
    }

    @Test void noGradesYetGivesZero() {
        assertEquals(0.0, GradeCalculator.weightedGpa(List.of()));
    }

    @Test void fGradePullsGpaDown() {
        // F (3cr) + A (3cr) = (0 + 12) / 6 = 2.0
        assertEquals(2.0, GradeCalculator.weightedGpa(List.of(
                new GradeEntry(3, "F"), new GradeEntry(3, "A"))), 0.001);
    }

    @Test void allFsGiveZero() {
        assertEquals(0.0, GradeCalculator.weightedGpa(List.of(
                new GradeEntry(3, "F"), new GradeEntry(4, "F"))), 0.001);
    }

    @Test void singleCourseGpaEqualsItsGradePoints() {
        assertEquals(3.67, GradeCalculator.weightedGpa(List.of(new GradeEntry(3, "A-"))), 0.001);
    }

    @Test void gpaRoundsToTwoDecimals() {
        // (4.0*3 + 3.33*3) / 6 = 3.665 -> 3.67
        assertEquals(3.67, GradeCalculator.weightedGpa(List.of(
                new GradeEntry(3, "A"), new GradeEntry(3, "B+"))), 0.001);
    }

    @Test void standingThresholds() {
        assertEquals("Dean's List", GradeCalculator.standingFor(4.0));
        assertEquals("Dean's List", GradeCalculator.standingFor(3.5));
        assertEquals("Good Standing", GradeCalculator.standingFor(3.49));
        assertEquals("Good Standing", GradeCalculator.standingFor(3.0));
        assertEquals("Satisfactory", GradeCalculator.standingFor(2.5));
        assertEquals("Satisfactory", GradeCalculator.standingFor(2.0));
        assertEquals("Probation", GradeCalculator.standingFor(1.99));
        assertEquals("Probation", GradeCalculator.standingFor(0.0));
    }
}
