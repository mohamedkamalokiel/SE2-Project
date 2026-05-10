package com.university.service;

import com.university.dto.AttendanceDtos;
import com.university.entity.Attendance;
import com.university.entity.Attendance.AttendanceStatus;
import com.university.repository.AttendanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;

    public AttendanceDtos.AttendanceResponse markAttendance(
            AttendanceDtos.MarkAttendanceRequest req, String markedBy) {

        if (attendanceRepository.existsByStudentIdAndCourseIdAndSessionDate(
                req.getStudentId(), req.getCourseId(), req.getSessionDate())) {
            // Update existing record
            Attendance existing = attendanceRepository
                    .findByStudentIdAndCourseIdAndSessionDate(
                            req.getStudentId(), req.getCourseId(), req.getSessionDate())
                    .get();
            existing.setStatus(req.getStatus());
            existing.setNotes(req.getNotes());
            existing.setMarkedBy(markedBy);
            return toResponse(attendanceRepository.save(existing));
        }

        Attendance attendance = Attendance.builder()
                .studentId(req.getStudentId())
                .studentName(req.getStudentName())
                .courseId(req.getCourseId())
                .courseCode(req.getCourseCode())
                .sessionDate(req.getSessionDate())
                .status(req.getStatus())
                .notes(req.getNotes())
                .markedBy(markedBy)
                .build();

        return toResponse(attendanceRepository.save(attendance));
    }

    public List<AttendanceDtos.AttendanceResponse> markBulkAttendance(
            AttendanceDtos.BulkAttendanceRequest req, String markedBy) {

        return req.getEntries().stream().map(entry -> {
            AttendanceDtos.MarkAttendanceRequest single = new AttendanceDtos.MarkAttendanceRequest();
            single.setStudentId(entry.getStudentId());
            single.setStudentName(entry.getStudentName());
            single.setCourseId(req.getCourseId());
            single.setCourseCode(req.getCourseCode());
            single.setSessionDate(req.getSessionDate());
            single.setStatus(entry.getStatus());
            single.setNotes(entry.getNotes());
            return markAttendance(single, markedBy);
        }).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AttendanceDtos.AttendanceResponse> getAttendanceByStudentAndCourse(
            Long studentId, Long courseId) {
        return attendanceRepository.findByStudentIdAndCourseId(studentId, courseId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AttendanceDtos.AttendanceResponse> getAttendanceBySession(
            Long courseId, LocalDate date) {
        return attendanceRepository.findByCourseIdAndSessionDate(courseId, date)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AttendanceDtos.AttendanceSummary getAttendanceSummary(Long studentId, Long courseId) {
        List<Attendance> records = attendanceRepository.findByStudentIdAndCourseId(studentId, courseId);
        if (records.isEmpty()) {
            throw new RuntimeException("No attendance records found");
        }

        long total   = records.size();
        long present = records.stream().filter(a -> a.getStatus() == AttendanceStatus.PRESENT).count();
        long absent  = records.stream().filter(a -> a.getStatus() == AttendanceStatus.ABSENT).count();
        long late    = records.stream().filter(a -> a.getStatus() == AttendanceStatus.LATE).count();
        long excused = records.stream().filter(a -> a.getStatus() == AttendanceStatus.EXCUSED).count();
        double pct   = total > 0 ? Math.round(((present + late) * 100.0 / total) * 100.0) / 100.0 : 0;

        Attendance sample = records.get(0);
        return AttendanceDtos.AttendanceSummary.builder()
                .studentId(studentId)
                .studentName(sample.getStudentName())
                .courseId(courseId)
                .courseCode(sample.getCourseCode())
                .totalSessions(total)
                .present(present)
                .absent(absent)
                .late(late)
                .excused(excused)
                .attendancePercentage(pct)
                .build();
    }

    @Transactional(readOnly = true)
    public List<AttendanceDtos.AttendanceResponse> getStudentAttendanceInRange(
            Long studentId, LocalDate from, LocalDate to) {
        return attendanceRepository.findByStudentIdAndDateRange(studentId, from, to)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private AttendanceDtos.AttendanceResponse toResponse(Attendance a) {
        return AttendanceDtos.AttendanceResponse.builder()
                .id(a.getId())
                .studentId(a.getStudentId())
                .studentName(a.getStudentName())
                .courseId(a.getCourseId())
                .courseCode(a.getCourseCode())
                .sessionDate(a.getSessionDate())
                .status(a.getStatus())
                .notes(a.getNotes())
                .markedBy(a.getMarkedBy())
                .createdAt(a.getCreatedAt())
                .build();
    }
}
