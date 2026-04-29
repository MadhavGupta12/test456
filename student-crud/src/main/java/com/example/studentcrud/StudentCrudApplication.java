package com.example.studentcrud;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Student CRUD Spring Boot application.
 *
 * Architecture overview:
 *   Controller  →  Service  →  Repository (JDBC)  →  PostgreSQL
 */
@SpringBootApplication
public class StudentCrudApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentCrudApplication.class, args);
    }
}
