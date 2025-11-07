package com.project.student_management.controller;

import com.project.student_management.entity.*;
import com.project.student_management.repository.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.util.*;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {
	private final EnrollmentRepository er;
	private final StudentRepository sr;
	private final CourseRepository cr;

	public EnrollmentController(EnrollmentRepository er, StudentRepository sr, CourseRepository cr) {
		this.er = er;
		this.sr = sr;
		this.cr = cr;
	}

	@GetMapping
	public List<Enrollment> all() {
		return er.findAll();
	}

	// Simple request body for enroll
	public static class EnrollReq {
		public Long studentId;
		public Long courseId;
		public String grade;
	}

	@PostMapping
	public ResponseEntity<?> enroll(@RequestBody EnrollReq body) {
		Student s = sr.findById(body.studentId).orElseThrow(() -> new NoSuchElementException("Student not found"));
		Course c = cr.findById(body.courseId).orElseThrow(() -> new NoSuchElementException("Course not found"));
		if (er.existsByStudent_IdAndCourse_Id(s.getId(), c.getId()))
			throw new IllegalArgumentException("Already enrolled");
		Enrollment e = new Enrollment(s, c, body.grade);
		return ResponseEntity.status(HttpStatus.CREATED).body(er.save(e));
	}

	@PatchMapping("/{id}/grade")
	public Enrollment setGrade(@PathVariable Long id, @RequestParam String grade) {
		Enrollment e = er.findById(id).orElseThrow(() -> new NoSuchElementException("Enrollment not found"));
		e.setGrade(grade);
		return er.save(e);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void unenroll(@PathVariable Long id) {
		er.deleteById(id);
	}

	@ExceptionHandler({ NoSuchElementException.class, IllegalArgumentException.class })
	public ResponseEntity<?> handle(RuntimeException ex) {
		return ResponseEntity.badRequest().body(ex.getMessage());
	}
}
