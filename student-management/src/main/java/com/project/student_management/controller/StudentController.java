package com.project.student_management.controller;

import com.project.student_management.entity.Student;
import com.project.student_management.repository.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.data.domain.*;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/students")

public class StudentController {
	private final StudentRepository repo;

	public StudentController(StudentRepository repo) {
		this.repo = repo;
	}

	@GetMapping
	public Page<Student> list(@RequestParam(required = false) String q, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
		if (q == null || q.isBlank())
			return repo.findAll(pageable);
		return repo.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(q, q, pageable);
	}

	@GetMapping("/{id}")
	public Student get(@PathVariable Long id) {
		return repo.findById(id).orElseThrow(() -> new NoSuchElementException("Student not found"));
	}

	@PostMapping
	public ResponseEntity<?> create(@RequestBody Student s) {
		repo.findByEmailIgnoreCase(s.getEmail()).ifPresent(x -> {
			throw new IllegalArgumentException("Email exists");
		});
		return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(s));
	}

	@PutMapping("/{id}")
	public Student update(@PathVariable Long id, @RequestBody Student s) {
		Student db = repo.findById(id).orElseThrow(() -> new NoSuchElementException("Student not found"));
		db.setFirstName(s.getFirstName());
		db.setLastName(s.getLastName());
		db.setEmail(s.getEmail());
		db.setDob(s.getDob());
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
