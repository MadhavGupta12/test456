package com.example.studentcrud.repository;

import com.example.studentcrud.model.Student;

import java.util.List;
import java.util.Optional;

/**
 * Repository contract for Student CRUD operations.
 * Implementations use JDBC (no ORM).
 */
public interface StudentRepository {

    /**
     * Inserts a new student and returns the saved student with its generated ID.
     *
     * @param student the student to insert (id field is ignored)
     * @return the saved student with the generated primary key
     */
    Student save(Student student);

    /**
     * Retrieves all student records from the database.
     *
     * @return list of all students (empty list if none exist)
     */
    List<Student> findAll();

    /**
     * Looks up a student by primary key.
     *
     * @param id the student's ID
     * @return an Optional containing the student, or empty if not found
     */
    Optional<Student> findById(Integer id);

    /**
     * Updates an existing student's fields.
     *
     * @param id      the ID of the student to update
     * @param student the new field values (id field is ignored)
     * @return the number of rows affected (1 if successful, 0 if not found)
     */
    int update(Integer id, Student student);

    /**
     * Deletes a student by primary key.
     *
     * @param id the ID of the student to delete
     * @return the number of rows affected (1 if successful, 0 if not found)
     */
    int deleteById(Integer id);
}
