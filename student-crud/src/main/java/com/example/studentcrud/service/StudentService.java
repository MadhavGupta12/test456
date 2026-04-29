package com.example.studentcrud.service;

import com.example.studentcrud.model.Student;

import java.util.List;

/**
 * Business logic contract for Student operations.
 */
public interface StudentService {

    /**
     * Creates and persists a new student.
     *
     * @param student the student data to save
     * @return the saved student with its generated ID
     */
    Student createStudent(Student student);

    /**
     * Retrieves all students from the database.
     *
     * @return a list of all students
     */
    List<Student> getAllStudents();

    /**
     * Retrieves a student by their ID.
     *
     * @param id the student's primary key
     * @return the found student
     * @throws com.example.studentcrud.exception.StudentNotFoundException if not found
     */
    Student getStudentById(Integer id);

    /**
     * Updates an existing student's information.
     *
     * @param id      the ID of the student to update
     * @param student the new student data
     * @return the updated student
     * @throws com.example.studentcrud.exception.StudentNotFoundException if not found
     */
    Student updateStudent(Integer id, Student student);

    /**
     * Deletes a student by their ID.
     *
     * @param id the student's primary key
     * @throws com.example.studentcrud.exception.StudentNotFoundException if not found
     */
    void deleteStudent(Integer id);
}
