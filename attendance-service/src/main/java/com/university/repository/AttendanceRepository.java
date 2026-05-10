package com.university.repository;

import com.university.entity.Attendance;
import com.university.entity.Attendance.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByStudentIdAndCourseId(Long studentId, Long courseId);

    List<Attendance> findByCourseIdAndSessionDate(Long courseId, LocalDate sessionDate);

    List<Attendance> findByStudentId(Long studentId);

    List<Attendance> findByCourseId(Long courseId);

    Optional<Attendance> findByStudentIdAndCourseIdAndSessionDate(
            Long studentId, Long courseId, LocalDate sessionDate);

    boolean existsByStudentIdAndCourseIdAndSessionDate(
            Long studentId, Long courseId, LocalDate sessionDate);

    long countByStudentIdAndCourseId(Long studentId, Long courseId);

    long countByStudentIdAndCourseIdAndStatus(Long studentId, Long courseId, AttendanceStatus status);

    @Query("SELECT a FROM Attendance a WHERE a.studentId = :studentId AND " +
           "a.sessionDate BETWEEN :from AND :to")
    List<Attendance> findByStudentIdAndDateRange(Long studentId, LocalDate from, LocalDate to);
}
