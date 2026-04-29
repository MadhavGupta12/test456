package com.example.studentcrud.controller;

import com.example.studentcrud.model.Student;
import com.example.studentcrud.service.StudentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing CRUD endpoints for the Student resource.
 *
 * Base URL: /students
 *
 * Endpoints:
 *   POST   /students        → Create a student
 *   GET    /students        → Retrieve all students
 *   GET    /students/{id}   → Retrieve a student by ID
 *   PUT    /students/{id}   → Update a student
 *   DELETE /students/{id}   → Delete a student
 */
@RestController
@RequestMapping("/students")
public class StudentController {

    private static final Logger logger = LoggerFactory.getLogger(StudentController.class);

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // -------------------------------------------------------
    // POST /students — Create a new student
    // -------------------------------------------------------

    /**
     * Creates a new student record.
     *
     * @param student request body containing name, email, and course
     * @return 201 Created with the saved student (including generated id)
     */
    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        logger.info("POST /students — name={}", student.getName());
        Student created = studentService.createStudent(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // -------------------------------------------------------
    // GET /students — Retrieve all students
    // -------------------------------------------------------

    /**
     * Returns a list of all student records.
     *
     * @return 200 OK with the list of students (may be empty)
     */
    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        logger.info("GET /students");
        List<Student> students = studentService.getAllStudents();
        return ResponseEntity.ok(students);
    }

    // -------------------------------------------------------
    // GET /students/{id} — Retrieve a student by ID
    // -------------------------------------------------------

    /**
     * Returns a single student by their ID.
     *
     * @param id path variable representing the student's primary key
     * @return 200 OK with the student, or 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Integer id) {
        logger.info("GET /students/{}", id);
        Student student = studentService.getStudentById(id);
        return ResponseEntity.ok(student);
    }

    // -------------------------------------------------------
    // PUT /students/{id} — Update an existing student
    // -------------------------------------------------------

    /**
     * Updates name, email, and course for the student with the given ID.
     *
     * @param id      path variable representing the student's primary key
     * @param student request body with updated fields
     * @return 200 OK with the updated student, or 404 if not found
     */
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(
            @PathVariable Integer id,
            @RequestBody Student student) {
        logger.info("PUT /students/{}", id);
        Student updated = studentService.updateStudent(id, student);
        return ResponseEntity.ok(updated);
    }

    // -------------------------------------------------------
    // DELETE /students/{id} — Delete a student
    // -------------------------------------------------------

    /**
     * Deletes the student record with the given ID.
     *
     * @param id path variable representing the student's primary key
     * @return 204 No Content on success, or 404 if not found
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Integer id) {
        logger.info("DELETE /students/{}", id);
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}
