package com.university.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "grades",
       uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "course_id", "assessment_type"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Grade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(nullable = false)
    private String studentName;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(nullable = false)
    private String courseCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssessmentType assessmentType;

    @Column(nullable = false)
    private String assessmentName;  // e.g. "Midterm Exam", "Quiz 1", "Final Project"

    @Column(nullable = false)
    private Double score;           // actual score

    @Column(nullable = false)
    private Double maxScore;        // out of

    @Column(nullable = false)
    private Double weight;          // percentage weight in final grade (0-100)

    private String feedback;

    private String gradedBy;        // instructor username

    @Column(updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public double getPercentage() {
        return maxScore > 0 ? (score / maxScore) * 100 : 0;
    }

    public enum AssessmentType {
        QUIZ, MIDTERM, FINAL_EXAM, ASSIGNMENT, PROJECT, LAB, PARTICIPATION
    }
}
