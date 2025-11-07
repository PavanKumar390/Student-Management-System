package com.project.student_management.repository;

import com.project.student_management.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
  boolean existsByStudent_IdAndCourse_Id(Long studentId, Long courseId);
}

