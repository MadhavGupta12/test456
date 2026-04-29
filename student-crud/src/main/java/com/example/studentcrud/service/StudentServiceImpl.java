package com.example.studentcrud.service;

import com.example.studentcrud.exception.StudentNotFoundException;
import com.example.studentcrud.model.Student;
import com.example.studentcrud.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Business logic for student management.
 */
@Service
public class StudentServiceImpl implements StudentService {

    private static final Logger logger = LoggerFactory.getLogger(StudentServiceImpl.class);

    private final StudentRepository studentRepository;

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public Student createStudent(Student student) {
        validateStudentFields(student);
        logger.info("Creating new student: {}", student.getName());
        Student saved = studentRepository.save(student);
        logger.info("Student created with id: {}", saved.getId());
        return saved;
    }

    @Override
    public List<Student> getAllStudents() {
        logger.info("Fetching all students");
        return studentRepository.findAll();
    }

    @Override
    public Student getStudentById(Integer id) {
        validateId(id);
        logger.info("Fetching student with id: {}", id);
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    @Override
    public Student updateStudent(Integer id, Student student) {
        validateId(id);
        getStudentById(id);
        validateStudentFields(student);

        logger.info("Updating student with id: {}", id);
        int rowsAffected = studentRepository.update(id, student);

        if (rowsAffected == 0) {
            throw new StudentNotFoundException(id);
        }

        student.setId(id);
        logger.info("Student with id {} updated successfully", id);
        return student;
    }

    @Override
    public void deleteStudent(Integer id) {
        validateId(id);
        getStudentById(id);

        logger.info("Deleting student with id: {}", id);
        int rowsAffected = studentRepository.deleteById(id);

        if (rowsAffected == 0) {
            throw new StudentNotFoundException(id);
        }

        logger.info("Student with id {} deleted successfully", id);
    }

    private void validateStudentFields(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student payload must not be null.");
        }
        if (student.getName() == null || student.getName().isBlank()) {
            throw new IllegalArgumentException("Student name must not be empty.");
        }
        if (student.getEmail() == null || student.getEmail().isBlank()) {
            throw new IllegalArgumentException("Student email must not be empty.");
        }
        if (student.getCourse() == null || student.getCourse().isBlank()) {
            throw new IllegalArgumentException("Student course must not be empty.");
        }

        student.setName(student.getName().trim());
        student.setEmail(student.getEmail().trim());
        student.setCourse(student.getCourse().trim());
    }

    private void validateId(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Student id must be a positive number.");
        }
    }
}
