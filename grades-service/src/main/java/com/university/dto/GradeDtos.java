package com.university.dto;

import com.university.entity.Grade.AssessmentType;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

public class GradeDtos {

    @Data
    public static class CreateGradeRequest {
        @NotNull  private Long studentId;
        @NotBlank private String studentName;
        @NotNull  private Long courseId;
        @NotBlank private String courseCode;
        @NotNull  private AssessmentType assessmentType;
        @NotBlank private String assessmentName;
        @NotNull @Min(0) private Double score;
        @NotNull @Min(1) private Double maxScore;
        @NotNull @Min(0) @Max(100) private Double weight;
        private String feedback;
    }

    @Data
    public static class UpdateGradeRequest {
        @Min(0) private Double score;
        private String feedback;
    }

    @Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class GradeResponse {
        private Long id;
        private Long studentId;
        private String studentName;
        private Long courseId;
        private String courseCode;
        private AssessmentType assessmentType;
        private String assessmentName;
        private Double score;
        private Double maxScore;
        private Double percentage;
        private Double weight;
        private String letterGrade;
        private String feedback;
        private String gradedBy;
        private LocalDateTime createdAt;
    }

    @Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class TranscriptResponse {
        private Long studentId;
        private String studentName;
        private List<CourseGradeSummary> courses;
        private Double gpa;
        private int totalCreditHours;
    }

    @Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class CourseGradeSummary {
        private Long courseId;
        private String courseCode;
        private Double weightedAverage;
        private String letterGrade;
        private Double gradePoints;
        private List<GradeResponse> assessments;
    }
}
