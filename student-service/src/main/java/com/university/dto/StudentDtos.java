package com.university.dto;

import com.university.entity.Student;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class StudentDtos {

    @Data
    public static class CreateStudentRequest {
        @NotBlank private String firstName;
        @NotBlank private String lastName;
        @Email @NotBlank private String email;
        private String phone;
        private LocalDate dateOfBirth;
        private String address;
        private Student.Gender gender;
        @NotBlank private String department;
        @NotNull private Integer enrollmentYear;
    }

    @Data
    public static class UpdateStudentRequest {
        private String firstName;
        private String lastName;
        private String phone;
        private String address;
        private Student.Status status;
    }

    @Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class StudentResponse {
        private Long id;
        private String studentId;
        private String firstName;
        private String lastName;
        private String email;
        private String phone;
        private LocalDate dateOfBirth;
        private String department;
        private Integer enrollmentYear;
        private Student.Status status;
        private LocalDateTime createdAt;
    }
}
