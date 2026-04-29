package com.example.studentcrud.repository;

import com.example.studentcrud.model.Student;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link StudentRepository}.
 * Uses {@link JdbcTemplate} for all database interactions.
 * No ORM — all SQL is written manually.
 */
@Repository
public class StudentRepositoryImpl implements StudentRepository {

    // -------------------------------------------------------
    // SQL Constants
    // -------------------------------------------------------
    private static final String SQL_INSERT =
            "INSERT INTO students (name, email, course) VALUES (?, ?, ?)";

    private static final String SQL_FIND_ALL =
            "SELECT id, name, email, course FROM students ORDER BY id";

    private static final String SQL_FIND_BY_ID =
            "SELECT id, name, email, course FROM students WHERE id = ?";

    private static final String SQL_UPDATE =
            "UPDATE students SET name = ?, email = ?, course = ? WHERE id = ?";

    private static final String SQL_DELETE_BY_ID =
            "DELETE FROM students WHERE id = ?";

    // -------------------------------------------------------
    // RowMapper – converts a ResultSet row into a Student
    // -------------------------------------------------------
    private final RowMapper<Student> studentRowMapper = (rs, rowNum) -> new Student(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("course")
    );

    // -------------------------------------------------------
    // Dependencies
    // -------------------------------------------------------
    private final JdbcTemplate jdbcTemplate;

    public StudentRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // -------------------------------------------------------
    // CRUD Operations
    // -------------------------------------------------------

    /**
     * Inserts a new student and returns the persisted record with the
     * database-generated primary key.
     */
    @Override
    public Student save(Student student) {
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    SQL_INSERT, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getCourse());
            return ps;
        }, keyHolder);

        // Retrieve the generated id and set it on the returned object
        Number generatedId = keyHolder.getKey();
        if (generatedId != null) {
            student.setId(generatedId.intValue());
        }
        return student;
    }

    /**
     * Returns all students ordered by their ID.
     */
    @Override
    public List<Student> findAll() {
        return jdbcTemplate.query(SQL_FIND_ALL, studentRowMapper);
    }

    /**
     * Returns the student with the given ID, or {@link Optional#empty()} if none.
     */
    @Override
    public Optional<Student> findById(Integer id) {
        List<Student> results = jdbcTemplate.query(SQL_FIND_BY_ID, studentRowMapper, id);
        return results.stream().findFirst();
    }

    /**
     * Updates name, email, and course for the student identified by {@code id}.
     *
     * @return 1 if updated, 0 if no matching row found
     */
    @Override
    public int update(Integer id, Student student) {
        return jdbcTemplate.update(
                SQL_UPDATE,
                student.getName(),
                student.getEmail(),
                student.getCourse(),
                id
        );
    }

    /**
     * Deletes the student with the given ID.
     *
     * @return 1 if deleted, 0 if no matching row found
     */
    @Override
    public int deleteById(Integer id) {
        return jdbcTemplate.update(SQL_DELETE_BY_ID, id);
    }
}
