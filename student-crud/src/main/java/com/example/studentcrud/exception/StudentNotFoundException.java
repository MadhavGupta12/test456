package com.example.studentcrud.exception;

/**
 * Thrown when a Student with the given ID is not found in the database.
 */
public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(Integer id) {
        super("Student not found with id: " + id);
    }

    public StudentNotFoundException(String message) {
        super(message);
    }
}
