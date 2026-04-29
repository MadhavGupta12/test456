package com.example.studentcrud.service;

import com.example.studentcrud.exception.StudentNotFoundException;
import com.example.studentcrud.model.Student;
import com.example.studentcrud.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentServiceImpl studentService;

    private Student sampleStudent;

    @BeforeEach
    void setUp() {
        sampleStudent = new Student(1, "Alice Johnson", "alice@example.com", "Computer Science");
    }

    // -------------------------------------------------------
    // createStudent
    // -------------------------------------------------------

    @Test
    @DisplayName("createStudent — saves and returns student with generated ID")
    void createStudent_success() {
        Student input = new Student("Alice Johnson", "alice@example.com", "Computer Science");
        when(studentRepository.save(any(Student.class))).thenReturn(sampleStudent);

        Student result = studentService.createStudent(input);

        assertThat(result.getId()).isEqualTo(1);
        assertThat(result.getName()).isEqualTo("Alice Johnson");
        verify(studentRepository, times(1)).save(input);
    }

    @Test
    @DisplayName("createStudent — throws IllegalArgumentException when name is blank")
    void createStudent_blankName_throws() {
        Student input = new Student("", "alice@example.com", "CS");

        assertThatThrownBy(() -> studentService.createStudent(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("name");
    }

    @Test
    @DisplayName("createStudent — throws IllegalArgumentException when email is null")
    void createStudent_nullEmail_throws() {
        Student input = new Student("Alice", null, "CS");

        assertThatThrownBy(() -> studentService.createStudent(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("email");
    }

    // -------------------------------------------------------
    // getAllStudents
    // -------------------------------------------------------

    @Test
    @DisplayName("getAllStudents — returns list of all students")
    void getAllStudents_success() {
        List<Student> mockList = Arrays.asList(
                sampleStudent,
                new Student(2, "Bob Smith", "bob@example.com", "Mathematics")
        );
        when(studentRepository.findAll()).thenReturn(mockList);

        List<Student> result = studentService.getAllStudents();

        assertThat(result).hasSize(2);
        verify(studentRepository, times(1)).findAll();
    }

    // -------------------------------------------------------
    // getStudentById
    // -------------------------------------------------------

    @Test
    @DisplayName("getStudentById — returns student when found")
    void getStudentById_found() {
        when(studentRepository.findById(1)).thenReturn(Optional.of(sampleStudent));

        Student result = studentService.getStudentById(1);

        assertThat(result.getId()).isEqualTo(1);
        assertThat(result.getEmail()).isEqualTo("alice@example.com");
    }

    @Test
    @DisplayName("getStudentById — throws StudentNotFoundException when not found")
    void getStudentById_notFound_throws() {
        when(studentRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getStudentById(99))
                .isInstanceOf(StudentNotFoundException.class)
                .hasMessageContaining("99");
    }

    // -------------------------------------------------------
    // updateStudent
    // -------------------------------------------------------

    @Test
    @DisplayName("updateStudent — updates and returns student")
    void updateStudent_success() {
        Student updatedData = new Student("Alice Updated", "alice.new@example.com", "Data Science");
        when(studentRepository.findById(1)).thenReturn(Optional.of(sampleStudent));
        when(studentRepository.update(eq(1), any(Student.class))).thenReturn(1);

        Student result = studentService.updateStudent(1, updatedData);

        assertThat(result.getId()).isEqualTo(1);
        assertThat(result.getName()).isEqualTo("Alice Updated");
        verify(studentRepository, times(1)).update(eq(1), any(Student.class));
    }

    @Test
    @DisplayName("updateStudent — throws StudentNotFoundException when student absent")
    void updateStudent_notFound_throws() {
        when(studentRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.updateStudent(
                99, new Student("X", "x@x.com", "CS")))
                .isInstanceOf(StudentNotFoundException.class);
    }

    // -------------------------------------------------------
    // deleteStudent
    // -------------------------------------------------------

    @Test
    @DisplayName("deleteStudent — deletes existing student without error")
    void deleteStudent_success() {
        when(studentRepository.findById(1)).thenReturn(Optional.of(sampleStudent));
        when(studentRepository.deleteById(1)).thenReturn(1);

        assertThatCode(() -> studentService.deleteStudent(1)).doesNotThrowAnyException();
        verify(studentRepository, times(1)).deleteById(1);
    }

    @Test
    @DisplayName("deleteStudent — throws StudentNotFoundException when not found")
    void deleteStudent_notFound_throws() {
        when(studentRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.deleteStudent(99))
                .isInstanceOf(StudentNotFoundException.class)
                .hasMessageContaining("99");
    }
}
