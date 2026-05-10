package com.university.dto;

import com.university.entity.Course;
import com.university.entity.Enrollment;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDateTime;

public class CourseDtos {

    @Data
    public static class CreateCourseRequest {
        @NotBlank private String courseCode;
        @NotBlank private String title;
        private String description;
        @NotNull @Min(1) private Integer creditHours;
        @NotBlank private String department;
        private String instructorId;
        private String instructorName;
        @NotNull @Min(1) private Integer maxCapacity;
        @NotBlank private String semester;
    }

    @Data
    public static class UpdateCourseRequest {
        private String title;
        private String description;
        private String instructorId;
        private String instructorName;
        private Integer maxCapacity;
        private Course.Status status;
    }

    @Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class CourseResponse {
        private Long id;
        private String courseCode;
        private String title;
        private String description;
        private Integer creditHours;
        private String department;
        private String instructorName;
        private Integer maxCapacity;
        private Integer currentEnrollment;
        private Integer availableSeats;
        private Course.Status status;
        private String semester;
        private LocalDateTime createdAt;
    }

    @Data
    public static class EnrollRequest {
        @NotNull private Long studentId;
        @NotBlank private String studentName;
    }

    @Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class EnrollmentResponse {
        private Long id;
        private Long studentId;
        private String studentName;
        private String courseCode;
        private String courseTitle;
        private Enrollment.Status status;
        private LocalDateTime enrolledAt;
    }
}
