package com.university.controller;

import com.university.dto.CourseDtos;
import com.university.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    public ResponseEntity<CourseDtos.CourseResponse> createCourse(
            @Valid @RequestBody CourseDtos.CreateCourseRequest request,
            @RequestHeader("X-User-Role") String role) {
        requireRole(role, "ADMIN", "INSTRUCTOR");
        return ResponseEntity.status(HttpStatus.CREATED).body(courseService.createCourse(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseDtos.CourseResponse> getCourse(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getCourseById(id));
    }

    @GetMapping
    public ResponseEntity<Page<CourseDtos.CourseResponse>> getAllCourses(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sortBy", defaultValue = "courseCode") String sortBy) {
        return ResponseEntity.ok(courseService.getAllCourses(PageRequest.of(page, size, Sort.by(sortBy))));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<CourseDtos.CourseResponse>> search(
            @RequestParam(name = "query") String query,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(courseService.searchCourses(query, PageRequest.of(page, size)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseDtos.CourseResponse> updateCourse(
            @PathVariable Long id,
            @RequestBody CourseDtos.UpdateCourseRequest request,
            @RequestHeader("X-User-Role") String role) {
        requireRole(role, "ADMIN", "INSTRUCTOR");
        return ResponseEntity.ok(courseService.updateCourse(id, request));
    }

    // ── Enrollment endpoints ──────────────────────────────────────────────────

    @PostMapping("/{courseId}/enroll")
    public ResponseEntity<CourseDtos.EnrollmentResponse> enroll(
            @PathVariable Long courseId,
            @Valid @RequestBody CourseDtos.EnrollRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(courseService.enrollStudent(courseId, request));
    }

    @DeleteMapping("/{courseId}/enroll/{studentId}")
    public ResponseEntity<CourseDtos.EnrollmentResponse> drop(
            @PathVariable Long courseId,
            @PathVariable Long studentId) {
        return ResponseEntity.ok(courseService.dropCourse(courseId, studentId));
    }

    @GetMapping("/{courseId}/enrollments")
    public ResponseEntity<List<CourseDtos.EnrollmentResponse>> getCourseEnrollments(
            @PathVariable Long courseId,
            @RequestHeader("X-User-Role") String role) {
        requireRole(role, "ADMIN", "INSTRUCTOR");
        return ResponseEntity.ok(courseService.getEnrollmentsByCourse(courseId));
    }

    @GetMapping("/enrollments/student/{studentId}")
    public ResponseEntity<List<CourseDtos.EnrollmentResponse>> getStudentEnrollments(
            @PathVariable Long studentId) {
        return ResponseEntity.ok(courseService.getEnrollmentsByStudent(studentId));
    }

    private void requireRole(String actual, String... allowed) {
        for (String r : allowed) {
            if (r.equalsIgnoreCase(actual)) return;
        }
        throw new org.springframework.security.access.AccessDeniedException(
                "Role " + actual + " is not authorized");
    }
}
