package com.example.studentcrud.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Represents a student record stored in the students table.
 */
public class Student {

    private Integer id;

    @NotBlank(message = "Student name must not be empty.")
    @Size(max = 100, message = "Student name must be 100 characters or fewer.")
    private String name;

    @NotBlank(message = "Student email must not be empty.")
    @Email(message = "Student email must be valid.")
    @Size(max = 150, message = "Student email must be 150 characters or fewer.")
    private String email;

    @NotBlank(message = "Student course must not be empty.")
    @Size(max = 100, message = "Student course must be 100 characters or fewer.")
    private String course;

    public Student() {
    }

    public Student(Integer id, String name, String email, String course) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.course = course;
    }

    public Student(String name, String email, String course) {
        this.name = name;
        this.email = email;
        this.course = course;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", course='" + course + '\'' +
                '}';
    }
}
