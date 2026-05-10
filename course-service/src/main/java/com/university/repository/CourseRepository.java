package com.university.repository;

import com.university.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    Optional<Course> findByCourseCode(String courseCode);
    boolean existsByCourseCode(String courseCode);
    List<Course> findByDepartment(String department);
    List<Course> findBySemester(String semester);
    List<Course> findByStatus(Course.Status status);

    @Query("SELECT c FROM Course c WHERE " +
           "LOWER(c.title) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(c.courseCode) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(c.department) LIKE LOWER(CONCAT('%', :q, '%'))")
    Page<Course> searchCourses(String q, Pageable pageable);
}
