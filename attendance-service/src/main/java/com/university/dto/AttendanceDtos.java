package com.university.dto;

import com.university.entity.Attendance.AttendanceStatus;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class AttendanceDtos {

    @Data
    public static class MarkAttendanceRequest {
        @NotNull private Long studentId;
        @NotBlank private String studentName;
        @NotNull private Long courseId;
        @NotBlank private String courseCode;
        @NotNull private LocalDate sessionDate;
        @NotNull private AttendanceStatus status;
        private String notes;
    }

    @Data
    public static class BulkAttendanceRequest {
        @NotNull private Long courseId;
        @NotBlank private String courseCode;
        @NotNull private LocalDate sessionDate;
        @NotNull @Size(min = 1) private List<StudentAttendanceEntry> entries;
    }

    @Data
    public static class StudentAttendanceEntry {
        @NotNull private Long studentId;
        @NotBlank private String studentName;
        @NotNull private AttendanceStatus status;
        private String notes;
    }

    @Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class AttendanceResponse {
        private Long id;
        private Long studentId;
        private String studentName;
        private Long courseId;
        private String courseCode;
        private LocalDate sessionDate;
        private AttendanceStatus status;
        private String notes;
        private String markedBy;
        private LocalDateTime createdAt;
    }

    @Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class AttendanceSummary {
        private Long studentId;
        private String studentName;
        private Long courseId;
        private String courseCode;
        private long totalSessions;
        private long present;
        private long absent;
        private long late;
        private long excused;
        private double attendancePercentage;
    }
}
