package com.university.controller;

import com.university.dto.GradeDtos;
import com.university.service.GradeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/grades")
@RequiredArgsConstructor
public class GradeController {

    private final GradeService gradeService;

    @PostMapping
    public ResponseEntity<GradeDtos.GradeResponse> submitGrade(
            @Valid @RequestBody GradeDtos.CreateGradeRequest request,
            @RequestHeader("X-User-Id") String gradedBy,
            @RequestHeader("X-User-Role") String role) {
        requireRole(role, "ADMIN", "INSTRUCTOR");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(gradeService.submitGrade(request, gradedBy));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GradeDtos.GradeResponse> updateGrade(
            @PathVariable Long id,
            @RequestBody GradeDtos.UpdateGradeRequest request,
            @RequestHeader("X-User-Role") String role) {
        requireRole(role, "ADMIN", "INSTRUCTOR");
        return ResponseEntity.ok(gradeService.updateGrade(id, request));
    }

    @GetMapping("/student/{studentId}/course/{courseId}")
    public ResponseEntity<List<GradeDtos.GradeResponse>> getGrades(
            @PathVariable Long studentId,
            @PathVariable Long courseId) {
        return ResponseEntity.ok(gradeService.getGradesByStudentAndCourse(studentId, courseId));
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<GradeDtos.GradeResponse>> getCourseGrades(
            @PathVariable Long courseId,
            @RequestHeader("X-User-Role") String role) {
        requireRole(role, "ADMIN", "INSTRUCTOR");
        return ResponseEntity.ok(gradeService.getGradesByCourse(courseId));
    }

    @GetMapping("/transcript/{studentId}")
    public ResponseEntity<GradeDtos.TranscriptResponse> getTranscript(
            @PathVariable Long studentId) {
        return ResponseEntity.ok(gradeService.getTranscript(studentId));
    }

    private void requireRole(String actual, String... allowed) {
        for (String r : allowed) {
            if (r.equalsIgnoreCase(actual)) return;
        }
        throw new org.springframework.security.access.AccessDeniedException(
                "Role " + actual + " is not authorized");
    }
}
