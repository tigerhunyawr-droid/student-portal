package com.taimoor.portal.dto;

import com.taimoor.portal.model.Enrolment;
import com.taimoor.portal.model.GradeCalculator;
import java.util.List;

/** Semester GPA + cumulative CGPA for one student, with academic standing. */
public record AcademicRecordResponse(Long studentId, String studentName, String registrationNumber,
                                     double cgpa, String standing,
                                     List<SemesterGpa> semesters,
                                     List<EnrolmentResponse> enrolments) {
    public record SemesterGpa(int semester, double gpa, int creditHours) {}

    public static AcademicRecordResponse of(Long studentId, String studentName, String registrationNumber,
                                            List<Enrolment> enrolments) {
        List<EnrolmentResponse> responses = enrolments.stream().map(EnrolmentResponse::from).toList();
        List<SemesterGpa> semesters = enrolments.stream()
                .collect(java.util.stream.Collectors.groupingBy(Enrolment::getSemester))
                .entrySet().stream()
                .sorted(java.util.Map.Entry.comparingByKey())
                .map(entry -> {
                    List<GradeCalculator.GradeEntry> graded = gradedEntries(entry.getValue());
                    int credits = graded.stream().mapToInt(GradeCalculator.GradeEntry::creditHours).sum();
                    return new SemesterGpa(entry.getKey(), GradeCalculator.weightedGpa(graded), credits);
                })
                .toList();
        double cgpa = GradeCalculator.weightedGpa(gradedEntries(enrolments));
        return new AcademicRecordResponse(studentId, studentName, registrationNumber, cgpa,
                GradeCalculator.standingFor(cgpa), semesters, responses);
    }

    private static List<GradeCalculator.GradeEntry> gradedEntries(List<Enrolment> enrolments) {
        return enrolments.stream()
                .filter(e -> e.getLetterGrade() != null)
                .map(e -> new GradeCalculator.GradeEntry(e.getCourse().getCreditHours(), e.getLetterGrade()))
                .toList();
    }
}
