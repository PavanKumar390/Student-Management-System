package com.project.student_management.controller;

import com.project.student_management.entity.Course;
import com.project.student_management.repository.CourseRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.util.*;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
	private final CourseRepository repo;

	public CourseController(CourseRepository repo) {
		this.repo = repo;
	}

	@GetMapping
	public List<Course> all() {
		return repo.findAll();
	}

	@PostMapping
	public ResponseEntity<?> create(@RequestBody Course c) {
		repo.findByCodeIgnoreCase(c.getCode()).ifPresent(x -> {
			throw new IllegalArgumentException("Code exists");
		});
		return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(c));
	}

	@PutMapping("/{id}")
	public Course update(@PathVariable Long id, @RequestBody Course c) {
		Course db = repo.findById(id).orElseThrow(() -> new NoSuchElementException("Course not found"));
		db.setCode(c.getCode());
		db.setTitle(c.getTitle());
		db.setCredits(c.getCredits());
		return repo.save(db);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		repo.deleteById(id);
	}

	@ExceptionHandler({ NoSuchElementException.class, IllegalArgumentException.class })
	public ResponseEntity<?> handle(RuntimeException ex) {
		return ResponseEntity.badRequest().body(ex.getMessage());
	}
}
