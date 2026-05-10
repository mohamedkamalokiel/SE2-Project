package com.university.controller;

import com.university.dto.AttendanceDtos;
import com.university.service.AttendanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping
    public ResponseEntity<AttendanceDtos.AttendanceResponse> mark(
            @Valid @RequestBody AttendanceDtos.MarkAttendanceRequest request,
            @RequestHeader("X-User-Id") String markedBy,
            @RequestHeader("X-User-Role") String role) {
        requireRole(role, "ADMIN", "INSTRUCTOR");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(attendanceService.markAttendance(request, markedBy));
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<AttendanceDtos.AttendanceResponse>> markBulk(
            @Valid @RequestBody AttendanceDtos.BulkAttendanceRequest request,
            @RequestHeader("X-User-Id") String markedBy,
            @RequestHeader("X-User-Role") String role) {
        requireRole(role, "ADMIN", "INSTRUCTOR");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(attendanceService.markBulkAttendance(request, markedBy));
    }

    @GetMapping("/student/{studentId}/course/{courseId}")
    public ResponseEntity<List<AttendanceDtos.AttendanceResponse>> getByStudentAndCourse(
            @PathVariable Long studentId,
            @PathVariable Long courseId) {
        return ResponseEntity.ok(attendanceService.getAttendanceByStudentAndCourse(studentId, courseId));
    }

    @GetMapping("/course/{courseId}/session")
    public ResponseEntity<List<AttendanceDtos.AttendanceResponse>> getBySession(
            @PathVariable Long courseId,
            @RequestParam(name = "date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(attendanceService.getAttendanceBySession(courseId, date));
    }

    @GetMapping("/summary/student/{studentId}/course/{courseId}")
    public ResponseEntity<AttendanceDtos.AttendanceSummary> getSummary(
            @PathVariable Long studentId,
            @PathVariable Long courseId) {
        return ResponseEntity.ok(attendanceService.getAttendanceSummary(studentId, courseId));
    }

    @GetMapping("/student/{studentId}/range")
    public ResponseEntity<List<AttendanceDtos.AttendanceResponse>> getInRange(
            @PathVariable Long studentId,
            @RequestParam(name = "from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "to")   @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(attendanceService.getStudentAttendanceInRange(studentId, from, to));
    }

    private void requireRole(String actual, String... allowed) {
        for (String r : allowed) {
            if (r.equalsIgnoreCase(actual)) return;
        }
        throw new org.springframework.security.access.AccessDeniedException(
                "Role " + actual + " is not authorized");
    }
}
