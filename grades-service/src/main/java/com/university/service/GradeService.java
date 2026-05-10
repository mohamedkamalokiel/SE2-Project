package com.university.service;

import com.university.dto.GradeDtos;
import com.university.entity.Grade;
import com.university.repository.GradeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class GradeService {

    private final GradeRepository gradeRepository;

    public GradeDtos.GradeResponse submitGrade(GradeDtos.CreateGradeRequest req, String gradedBy) {
        Grade grade = Grade.builder()
                .studentId(req.getStudentId())
                .studentName(req.getStudentName())
                .courseId(req.getCourseId())
                .courseCode(req.getCourseCode())
                .assessmentType(req.getAssessmentType())
                .assessmentName(req.getAssessmentName())
                .score(req.getScore())
                .maxScore(req.getMaxScore())
                .weight(req.getWeight())
                .feedback(req.getFeedback())
                .gradedBy(gradedBy)
                .build();
        return toResponse(gradeRepository.save(grade));
    }

    public GradeDtos.GradeResponse updateGrade(Long id, GradeDtos.UpdateGradeRequest req) {
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Grade not found: " + id));
        if (req.getScore() != null) grade.setScore(req.getScore());
        if (req.getFeedback() != null) grade.setFeedback(req.getFeedback());
        return toResponse(gradeRepository.save(grade));
    }

    @Transactional(readOnly = true)
    public List<GradeDtos.GradeResponse> getGradesByStudentAndCourse(Long studentId, Long courseId) {
        return gradeRepository.findByStudentIdAndCourseId(studentId, courseId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<GradeDtos.GradeResponse> getGradesByCourse(Long courseId) {
        return gradeRepository.findByCourseId(courseId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public GradeDtos.TranscriptResponse getTranscript(Long studentId) {
        List<Grade> grades = gradeRepository.findByStudentId(studentId);
        if (grades.isEmpty()) throw new RuntimeException("No grades found for student: " + studentId);

        String studentName = grades.get(0).getStudentName();

        // Group by courseId
        Map<Long, List<Grade>> byCourse = grades.stream()
                .collect(Collectors.groupingBy(Grade::getCourseId));

        List<GradeDtos.CourseGradeSummary> summaries = byCourse.entrySet().stream()
                .map(e -> buildCourseSummary(e.getKey(), e.getValue()))
                .collect(Collectors.toList());

        double gpa = summaries.stream()
                .mapToDouble(GradeDtos.CourseGradeSummary::getGradePoints)
                .average().orElse(0.0);

        return GradeDtos.TranscriptResponse.builder()
                .studentId(studentId)
                .studentName(studentName)
                .courses(summaries)
                .gpa(Math.round(gpa * 100.0) / 100.0)
                .totalCreditHours(summaries.size() * 3) // simplified
                .build();
    }

    private GradeDtos.CourseGradeSummary buildCourseSummary(Long courseId, List<Grade> grades) {
        double totalWeight = grades.stream().mapToDouble(Grade::getWeight).sum();
        double weightedSum = grades.stream()
                .mapToDouble(g -> (g.getScore() / g.getMaxScore()) * g.getWeight())
                .sum();
        double weightedAvg = totalWeight > 0 ? (weightedSum / totalWeight) * 100 : 0;
        String letter = toLetter(weightedAvg);
        double points = toGradePoints(letter);

        return GradeDtos.CourseGradeSummary.builder()
                .courseId(courseId)
                .courseCode(grades.get(0).getCourseCode())
                .weightedAverage(Math.round(weightedAvg * 100.0) / 100.0)
                .letterGrade(letter)
                .gradePoints(points)
                .assessments(grades.stream().map(this::toResponse).collect(Collectors.toList()))
                .build();
    }

    private String toLetter(double pct) {
        if (pct >= 93) return "A";
        if (pct >= 90) return "A-";
        if (pct >= 87) return "B+";
        if (pct >= 83) return "B";
        if (pct >= 80) return "B-";
        if (pct >= 77) return "C+";
        if (pct >= 73) return "C";
        if (pct >= 70) return "C-";
        if (pct >= 67) return "D+";
        if (pct >= 60) return "D";
        return "F";
    }

    private double toGradePoints(String letter) {
        return switch (letter) {
            case "A"  -> 4.0;
            case "A-" -> 3.7;
            case "B+" -> 3.3;
            case "B"  -> 3.0;
            case "B-" -> 2.7;
            case "C+" -> 2.3;
            case "C"  -> 2.0;
            case "C-" -> 1.7;
            case "D+" -> 1.3;
            case "D"  -> 1.0;
            default   -> 0.0;
        };
    }

    private GradeDtos.GradeResponse toResponse(Grade g) {
        double pct = g.getPercentage();
        return GradeDtos.GradeResponse.builder()
                .id(g.getId())
                .studentId(g.getStudentId())
                .studentName(g.getStudentName())
                .courseId(g.getCourseId())
                .courseCode(g.getCourseCode())
                .assessmentType(g.getAssessmentType())
                .assessmentName(g.getAssessmentName())
                .score(g.getScore())
                .maxScore(g.getMaxScore())
                .percentage(Math.round(pct * 100.0) / 100.0)
                .weight(g.getWeight())
                .letterGrade(toLetter(pct))
                .feedback(g.getFeedback())
                .gradedBy(g.getGradedBy())
                .createdAt(g.getCreatedAt())
                .build();
    }
}
