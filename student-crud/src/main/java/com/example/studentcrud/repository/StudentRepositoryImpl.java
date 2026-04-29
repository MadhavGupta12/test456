package com.example.studentcrud.repository;

import com.example.studentcrud.model.Student;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link StudentRepository}.
 */
@Repository
public class StudentRepositoryImpl implements StudentRepository {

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

    private final RowMapper<Student> studentRowMapper = (rs, rowNum) -> new Student(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("course")
    );

    private final JdbcTemplate jdbcTemplate;

    public StudentRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Student save(Student student) {
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(SQL_INSERT, new String[]{"id"});
            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getCourse());
            return ps;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new IllegalStateException("Database did not return a generated student id.");
        }

        student.setId(generatedId.intValue());
        return student;
    }

    @Override
    public List<Student> findAll() {
        return jdbcTemplate.query(SQL_FIND_ALL, studentRowMapper);
    }

    @Override
    public Optional<Student> findById(Integer id) {
        List<Student> results = jdbcTemplate.query(SQL_FIND_BY_ID, studentRowMapper, id);
        return results.stream().findFirst();
    }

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

    @Override
    public int deleteById(Integer id) {
        return jdbcTemplate.update(SQL_DELETE_BY_ID, id);
    }
}
