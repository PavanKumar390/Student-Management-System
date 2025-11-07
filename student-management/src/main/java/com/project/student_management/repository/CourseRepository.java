package com.project.student_management.repository;

import com.project.student_management.entity.Course;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
	Optional<Course> findByCodeIgnoreCase(String code);
}
