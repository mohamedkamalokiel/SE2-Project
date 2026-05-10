package com.university.controller;

import com.university.dto.StudentDtos;
import com.university.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    // ADMIN, INSTRUCTOR only
    @PostMapping
    public ResponseEntity<StudentDtos.StudentResponse> createStudent(
            @Valid @RequestBody StudentDtos.CreateStudentRequest request,
            @RequestHeader("X-User-Role") String role) {
        requireRole(role, "ADMIN");
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.createStudent(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentDtos.StudentResponse> getStudent(
            @PathVariable Long id,
            @RequestHeader("X-User-Role") String role) {
        return ResponseEntity.ok(studentService.getStudentById(id));
    }

    @GetMapping("/sid/{studentId}")
    public ResponseEntity<StudentDtos.StudentResponse> getStudentByStudentId(
            @PathVariable String studentId) {
        return ResponseEntity.ok(studentService.getStudentByStudentId(studentId));
    }

    @GetMapping
    public ResponseEntity<Page<StudentDtos.StudentResponse>> getAllStudents(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sortBy", defaultValue = "id") String sortBy) {
        return ResponseEntity.ok(studentService.getAllStudents(
                PageRequest.of(page, size, Sort.by(sortBy))));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<StudentDtos.StudentResponse>> searchStudents(
            @RequestParam(name = "query") String query,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(studentService.searchStudents(
                query, PageRequest.of(page, size)));
    }

    @GetMapping("/department/{department}")
    public ResponseEntity<List<StudentDtos.StudentResponse>> getByDepartment(
            @PathVariable String department) {
        return ResponseEntity.ok(studentService.getStudentsByDepartment(department));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentDtos.StudentResponse> updateStudent(
            @PathVariable Long id,
            @RequestBody StudentDtos.UpdateStudentRequest request,
            @RequestHeader("X-User-Role") String role) {
        requireRole(role, "ADMIN", "INSTRUCTOR");
        return ResponseEntity.ok(studentService.updateStudent(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(
            @PathVariable Long id,
            @RequestHeader("X-User-Role") String role) {
        requireRole(role, "ADMIN");
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    private void requireRole(String actual, String... allowed) {
        for (String r : allowed) {
            if (r.equalsIgnoreCase(actual)) return;
        }
        throw new org.springframework.security.access.AccessDeniedException(
                "Role " + actual + " is not authorized for this action");
    }
}
