package com.project.student_management.repository;

import com.project.student_management.entity.Student;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import org.springframework.data.domain.*;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
	Optional<Student> findByEmailIgnoreCase(String email);

	Page<Student> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String f, String l,
			Pageable pageable);
}