package com.university.repository;

import com.university.entity.Grade;
import com.university.entity.Grade.AssessmentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {
    List<Grade> findByStudentId(Long studentId);
    List<Grade> findByCourseId(Long courseId);
    List<Grade> findByStudentIdAndCourseId(Long studentId, Long courseId);
    Optional<Grade> findByStudentIdAndCourseIdAndAssessmentType(
            Long studentId, Long courseId, AssessmentType type);
    boolean existsByStudentIdAndCourseIdAndAssessmentType(
            Long studentId, Long courseId, AssessmentType type);
    List<Grade> findByCourseIdAndAssessmentType(Long courseId, AssessmentType type);
}
