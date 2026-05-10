package com.university.service;

import com.university.dto.CourseDtos;
import com.university.entity.Course;
import com.university.entity.Enrollment;
import com.university.repository.CourseRepository;
import com.university.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CourseService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public CourseDtos.CourseResponse createCourse(CourseDtos.CreateCourseRequest req) {
        if (courseRepository.existsByCourseCode(req.getCourseCode())) {
            throw new IllegalArgumentException("Course code already exists: " + req.getCourseCode());
        }
        Course course = Course.builder()
                .courseCode(req.getCourseCode())
                .title(req.getTitle())
                .description(req.getDescription())
                .creditHours(req.getCreditHours())
                .department(req.getDepartment())
                .instructorId(req.getInstructorId())
                .instructorName(req.getInstructorName())
                .maxCapacity(req.getMaxCapacity())
                .currentEnrollment(0)
                .semester(req.getSemester())
                .status(Course.Status.ACTIVE)
                .build();
        return toResponse(courseRepository.save(course));
    }

    @Transactional(readOnly = true)
    public CourseDtos.CourseResponse getCourseById(Long id) {
        return toResponse(findById(id));
    }

    @Transactional(readOnly = true)
    public Page<CourseDtos.CourseResponse> getAllCourses(Pageable pageable) {
        return courseRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<CourseDtos.CourseResponse> searchCourses(String query, Pageable pageable) {
        return courseRepository.searchCourses(query, pageable).map(this::toResponse);
    }

    public CourseDtos.CourseResponse updateCourse(Long id, CourseDtos.UpdateCourseRequest req) {
        Course course = findById(id);
        if (req.getTitle() != null) course.setTitle(req.getTitle());
        if (req.getDescription() != null) course.setDescription(req.getDescription());
        if (req.getInstructorId() != null) course.setInstructorId(req.getInstructorId());
        if (req.getInstructorName() != null) course.setInstructorName(req.getInstructorName());
        if (req.getMaxCapacity() != null) course.setMaxCapacity(req.getMaxCapacity());
        if (req.getStatus() != null) course.setStatus(req.getStatus());
        return toResponse(courseRepository.save(course));
    }

    // ── Enrollment ────────────────────────────────────────────────────────────

    public CourseDtos.EnrollmentResponse enrollStudent(Long courseId, CourseDtos.EnrollRequest req) {
        Course course = findById(courseId);

        if (course.getStatus() != Course.Status.ACTIVE) {
            throw new IllegalStateException("Course is not active for enrollment");
        }

        if (enrollmentRepository.existsByStudentIdAndCourseId(req.getStudentId(), courseId)) {
            throw new IllegalArgumentException("Student is already enrolled in this course");
        }

        Enrollment.Status enrollStatus;
        if (course.hasCapacity()) {
            enrollStatus = Enrollment.Status.ENROLLED;
            course.setCurrentEnrollment(course.getCurrentEnrollment() + 1);
            courseRepository.save(course);
        } else {
            enrollStatus = Enrollment.Status.WAITLISTED;
        }

        Enrollment enrollment = Enrollment.builder()
                .studentId(req.getStudentId())
                .studentName(req.getStudentName())
                .course(course)
                .status(enrollStatus)
                .build();

        return toEnrollResponse(enrollmentRepository.save(enrollment));
    }

    public CourseDtos.EnrollmentResponse dropCourse(Long courseId, Long studentId) {
        Enrollment enrollment = enrollmentRepository
                .findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> new RuntimeException("Enrollment not found"));

        if (enrollment.getStatus() == Enrollment.Status.ENROLLED) {
            Course course = enrollment.getCourse();
            course.setCurrentEnrollment(Math.max(0, course.getCurrentEnrollment() - 1));
            courseRepository.save(course);
        }

        enrollment.setStatus(Enrollment.Status.DROPPED);
        return toEnrollResponse(enrollmentRepository.save(enrollment));
    }

    @Transactional(readOnly = true)
    public List<CourseDtos.EnrollmentResponse> getEnrollmentsByStudent(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId)
                .stream().map(this::toEnrollResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CourseDtos.EnrollmentResponse> getEnrollmentsByCourse(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId)
                .stream().map(this::toEnrollResponse).collect(Collectors.toList());
    }

    private Course findById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found: " + id));
    }

    private CourseDtos.CourseResponse toResponse(Course c) {
        return CourseDtos.CourseResponse.builder()
                .id(c.getId())
                .courseCode(c.getCourseCode())
                .title(c.getTitle())
                .description(c.getDescription())
                .creditHours(c.getCreditHours())
                .department(c.getDepartment())
                .instructorName(c.getInstructorName())
                .maxCapacity(c.getMaxCapacity())
                .currentEnrollment(c.getCurrentEnrollment())
                .availableSeats(c.getMaxCapacity() - c.getCurrentEnrollment())
                .status(c.getStatus())
                .semester(c.getSemester())
                .createdAt(c.getCreatedAt())
                .build();
    }

    private CourseDtos.EnrollmentResponse toEnrollResponse(Enrollment e) {
        return CourseDtos.EnrollmentResponse.builder()
                .id(e.getId())
                .studentId(e.getStudentId())
                .studentName(e.getStudentName())
                .courseCode(e.getCourse().getCourseCode())
                .courseTitle(e.getCourse().getTitle())
                .status(e.getStatus())
                .enrolledAt(e.getEnrolledAt())
                .build();
    }
}
