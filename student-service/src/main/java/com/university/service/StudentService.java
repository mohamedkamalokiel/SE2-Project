package com.university.service;

import com.university.dto.StudentDtos;
import com.university.entity.Student;
import com.university.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentDtos.StudentResponse createStudent(StudentDtos.CreateStudentRequest request) {
        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        Student student = Student.builder()
                .studentId(generateStudentId())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .dateOfBirth(request.getDateOfBirth())
                .address(request.getAddress())
                .gender(request.getGender())
                .department(request.getDepartment())
                .enrollmentYear(request.getEnrollmentYear())
                .status(Student.Status.ACTIVE)
                .build();

        return toResponse(studentRepository.save(student));
    }

    @Transactional(readOnly = true)
    public StudentDtos.StudentResponse getStudentById(Long id) {
        return toResponse(findStudentById(id));
    }

    @Transactional(readOnly = true)
    public StudentDtos.StudentResponse getStudentByStudentId(String studentId) {
        return toResponse(studentRepository.findByStudentId(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found: " + studentId)));
    }

    @Transactional(readOnly = true)
    public Page<StudentDtos.StudentResponse> getAllStudents(Pageable pageable) {
        return studentRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<StudentDtos.StudentResponse> searchStudents(String query, Pageable pageable) {
        return studentRepository.searchStudents(query, pageable).map(this::toResponse);
    }

    public StudentDtos.StudentResponse updateStudent(Long id, StudentDtos.UpdateStudentRequest request) {
        Student student = findStudentById(id);
        if (request.getFirstName() != null) student.setFirstName(request.getFirstName());
        if (request.getLastName() != null) student.setLastName(request.getLastName());
        if (request.getPhone() != null) student.setPhone(request.getPhone());
        if (request.getAddress() != null) student.setAddress(request.getAddress());
        if (request.getStatus() != null) student.setStatus(request.getStatus());
        return toResponse(studentRepository.save(student));
    }

    public void deleteStudent(Long id) {
        Student student = findStudentById(id);
        student.setStatus(Student.Status.INACTIVE);
        studentRepository.save(student);
    }

    @Transactional(readOnly = true)
    public List<StudentDtos.StudentResponse> getStudentsByDepartment(String department) {
        return studentRepository.findByDepartment(department).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    private Student findStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + id));
    }

    private String generateStudentId() {
        // Use max DB primary key + 1 so deleting records never causes duplicate student IDs
        long next = studentRepository.findMaxId().orElse(0L) + 1;
        String candidate = String.format("STU-%d-%03d", Year.now().getValue(), next);
        // Safety loop: keep incrementing until we find one that doesn't exist
        while (studentRepository.existsByStudentId(candidate)) {
            next++;
            candidate = String.format("STU-%d-%03d", Year.now().getValue(), next);
        }
        return candidate;
    }

    private StudentDtos.StudentResponse toResponse(Student s) {
        return StudentDtos.StudentResponse.builder()
                .id(s.getId())
                .studentId(s.getStudentId())
                .firstName(s.getFirstName())
                .lastName(s.getLastName())
                .email(s.getEmail())
                .phone(s.getPhone())
                .dateOfBirth(s.getDateOfBirth())
                .department(s.getDepartment())
                .enrollmentYear(s.getEnrollmentYear())
                .status(s.getStatus())
                .createdAt(s.getCreatedAt())
                .build();
    }
}
