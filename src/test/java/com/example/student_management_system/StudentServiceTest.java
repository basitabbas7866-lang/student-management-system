
package com.example.student_management_system;

import com.example.student_management_system.entity.Student;
import com.example.student_management_system.repository.StudentRepository;
import com.example.student_management_system.service.StudentService;
import com.example.student_management_system.dto.StudentResponseDTO;
import com.example.student_management_system.exception.StudentNotFoundException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.student_management_system.dto.StudentRequestDTO;
import com.example.student_management_system.exception.DuplicateEmailException;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import static org.mockito.ArgumentMatchers.any;

import static org.mockito.ArgumentMatchers.eq;
import static org.junit.jupiter.api.Assertions.assertTrue;


@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    void getStudentById_shouldReturnStudent_whenStudentExists() {

        // Arrange
        Student student = new Student();
        student.setId(8L);
        student.setName("Rahul");
        student.setEmail("rahul@gmail.com");
        student.setAge(23);

        when(studentRepository.findById(8L))
                .thenReturn(Optional.of(student));

        // Act
        StudentResponseDTO result = studentService.getStudentById(8L);

        // Assert
        assertNotNull(result);
        assertEquals(8L, result.getId());
        assertEquals("Rahul", result.getName());
        assertEquals("rahul@gmail.com", result.getEmail());
        assertEquals(23, result.getAge());

        verify(studentRepository, times(1)).findById(8L);
    }
    @Test
    void getStudentById_shouldThrowException_whenStudentDoesNotExist() {

        // Arrange
        when(studentRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                StudentNotFoundException.class,
                () -> studentService.getStudentById(999L)
        );

        verify(studentRepository, times(1)).findById(999L);
    }
    @Test
    void addStudent_shouldSaveStudent_whenEmailDoesNotExist() {

        // Arrange
        StudentRequestDTO request = new StudentRequestDTO();
        request.setName("Amit");
        request.setEmail("amit@gmail.com");
        request.setAge(22);

        Student savedStudent = new Student();
        savedStudent.setId(15L);
        savedStudent.setName("Amit");
        savedStudent.setEmail("amit@gmail.com");
        savedStudent.setAge(22);

        when(studentRepository.existsByEmail("amit@gmail.com"))
                .thenReturn(false);

        when(studentRepository.save(any(Student.class)))
                .thenReturn(savedStudent);

        // Act
        StudentResponseDTO result = studentService.addStudent(request);

        // Assert
        assertNotNull(result);
        assertEquals(15L, result.getId());
        assertEquals("Amit", result.getName());
        assertEquals("amit@gmail.com", result.getEmail());
        assertEquals(22, result.getAge());

        verify(studentRepository, times(1)).existsByEmail("amit@gmail.com");
        verify(studentRepository, times(1)).save(any(Student.class));
    }
    @Test
    void addStudent_shouldThrowException_whenEmailAlreadyExists() {

        // Arrange
        StudentRequestDTO request = new StudentRequestDTO();
        request.setName("Amit");
        request.setEmail("amit@gmail.com");
        request.setAge(22);

        when(studentRepository.existsByEmail("amit@gmail.com"))
                .thenReturn(true);

        // Act + Assert
        assertThrows(
                DuplicateEmailException.class,
                () -> studentService.addStudent(request)
        );

        verify(studentRepository, times(1)).existsByEmail("amit@gmail.com");

        verify(studentRepository, never()).save(any(Student.class));
    }
    @Test
    void deleteStudent_shouldDeleteStudent_whenStudentExists() {

        // Arrange
        Student student = new Student();
        student.setId(8L);
        student.setName("Rahul");
        student.setEmail("rahul@gmail.com");
        student.setAge(23);

        when(studentRepository.findById(8L))
                .thenReturn(Optional.of(student));

        // Act
        studentService.deleteStudent(8L);

        // Assert
        verify(studentRepository, times(1)).findById(8L);

        verify(studentRepository, times(1)).delete(student);
    }
    @Test
    void deleteStudent_shouldThrowException_whenStudentDoesNotExist() {

        // Arrange
        when(studentRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                StudentNotFoundException.class,
                () -> studentService.deleteStudent(999L)
        );

        verify(studentRepository, times(1)).findById(999L);

        verify(studentRepository, never()).delete(any(Student.class));
    }
    @Test
    void updateStudent_shouldUpdateStudent_whenStudentExists() {

        // Arrange
        Student existingStudent = new Student();
        existingStudent.setId(8L);
        existingStudent.setName("Rahul");
        existingStudent.setEmail("rahul@gmail.com");
        existingStudent.setAge(23);

        StudentRequestDTO request = new StudentRequestDTO();
        request.setName("Rahul Updated");
        request.setEmail("rahulupdated@gmail.com");
        request.setAge(24);

        when(studentRepository.findById(8L))
                .thenReturn(Optional.of(existingStudent));

        when(studentRepository.existsByEmailAndIdNot(
                "rahulupdated@gmail.com", 8L))
                .thenReturn(false);

        when(studentRepository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        StudentResponseDTO result = studentService.updateStudent(8L, request);

        // Assert
        assertNotNull(result);
        assertEquals(8L, result.getId());
        assertEquals("Rahul Updated", result.getName());
        assertEquals("rahulupdated@gmail.com", result.getEmail());
        assertEquals(24, result.getAge());

        verify(studentRepository, times(1)).findById(8L);

        verify(studentRepository, times(1))
                .existsByEmailAndIdNot("rahulupdated@gmail.com", 8L);

        verify(studentRepository, times(1)).save(existingStudent);
    }
    @Test
    void updateStudent_shouldThrowException_whenStudentDoesNotExist() {

        // Arrange
        StudentRequestDTO request = new StudentRequestDTO();
        request.setName("Amit");
        request.setEmail("amit@gmail.com");
        request.setAge(22);

        when(studentRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(
                StudentNotFoundException.class,
                () -> studentService.updateStudent(999L, request)
        );

        verify(studentRepository, times(1)).findById(999L);

        verify(studentRepository, never()).save(any(Student.class));

        verify(studentRepository, never())
                .existsByEmailAndIdNot(anyString(), anyLong());
    }
    @Test
    void updateStudent_shouldThrowException_whenEmailAlreadyExists() {

        // Arrange
        Student existingStudent = new Student();
        existingStudent.setId(8L);
        existingStudent.setName("Rahul");
        existingStudent.setEmail("rahul@gmail.com");
        existingStudent.setAge(23);

        StudentRequestDTO request = new StudentRequestDTO();
        request.setName("Rahul Updated");
        request.setEmail("aman@gmail.com");
        request.setAge(24);

        when(studentRepository.findById(8L))
                .thenReturn(Optional.of(existingStudent));

        when(studentRepository.existsByEmailAndIdNot(
                "aman@gmail.com", 8L))
                .thenReturn(true);

        // Act + Assert
        assertThrows(
                DuplicateEmailException.class,
                () -> studentService.updateStudent(8L, request)
        );

        verify(studentRepository, times(1))
                .existsByEmailAndIdNot("aman@gmail.com", 8L);

        verify(studentRepository, never()).save(any(Student.class));
    }
    @Test
    void getAllStudents_shouldReturnAllStudents() {

        // Arrange
        Student student1 = new Student();
        student1.setId(1L);
        student1.setName("Rahul");
        student1.setEmail("rahul@gmail.com");
        student1.setAge(23);

        Student student2 = new Student();
        student2.setId(2L);
        student2.setName("Aman");
        student2.setEmail("aman@gmail.com");
        student2.setAge(22);

        when(studentRepository.findAll())
                .thenReturn(List.of(student1, student2));

        // Act
        List<StudentResponseDTO> result = studentService.getAllStudents();

        // Assert
        assertEquals(2, result.size());

        assertEquals("Rahul", result.get(0).getName());
        assertEquals("Aman", result.get(1).getName());

        assertEquals("rahul@gmail.com", result.get(0).getEmail());
        assertEquals("aman@gmail.com", result.get(1).getEmail());

        verify(studentRepository, times(1)).findAll();
    }
    @Test
    void searchStudentsByName_shouldReturnMatchingStudents() {

        // Arrange
        Student student1 = new Student();
        student1.setId(1L);
        student1.setName("Rahul Kumar");
        student1.setEmail("rahul@gmail.com");
        student1.setAge(23);

        Student student2 = new Student();
        student2.setId(2L);
        student2.setName("Rahul Sharma");
        student2.setEmail("sharma@gmail.com");
        student2.setAge(22);

        when(studentRepository.findByNameContainingIgnoreCase("rahul"))
                .thenReturn(List.of(student1, student2));

        // Act
        List<StudentResponseDTO> result =
                studentService.searchStudentsByName("rahul");

        // Assert
        assertEquals(2, result.size());

        assertEquals("Rahul Kumar", result.get(0).getName());
        assertEquals("Rahul Sharma", result.get(1).getName());

        verify(studentRepository, times(1))
                .findByNameContainingIgnoreCase("rahul");
    }
    @Test
    void searchStudentsByEmail_shouldReturnMatchingStudents() {

        // Arrange
        Student student1 = new Student();
        student1.setId(1L);
        student1.setName("Rahul");
        student1.setEmail("rahul@gmail.com");
        student1.setAge(23);

        Student student2 = new Student();
        student2.setId(2L);
        student2.setName("Aman");
        student2.setEmail("aman@gmail.com");
        student2.setAge(22);

        when(studentRepository.findByEmailContainingIgnoreCase("gmail"))
                .thenReturn(List.of(student1, student2));

        // Act
        List<StudentResponseDTO> result =
                studentService.searchStudentsByEmail("gmail");

        // Assert
        assertEquals(2, result.size());

        assertEquals("rahul@gmail.com", result.get(0).getEmail());
        assertEquals("aman@gmail.com", result.get(1).getEmail());

        verify(studentRepository, times(1))
                .findByEmailContainingIgnoreCase("gmail");
    }
    @Test
    void searchStudentsByKeyword_shouldReturnMatchingStudents() {

        // Arrange
        Student student1 = new Student();
        student1.setId(1L);
        student1.setName("Rahul");
        student1.setEmail("rahul@gmail.com");
        student1.setAge(23);

        Student student2 = new Student();
        student2.setId(2L);
        student2.setName("Aman");
        student2.setEmail("aman@gmail.com");
        student2.setAge(22);

        when(studentRepository.searchByKeyword("gmail"))
                .thenReturn(List.of(student1, student2));

        // Act
        List<StudentResponseDTO> result =
                studentService.searchStudentsByKeyword("gmail");

        // Assert
        assertEquals(2, result.size());

        assertEquals("Rahul", result.get(0).getName());
        assertEquals("Aman", result.get(1).getName());

        verify(studentRepository, times(1))
                .searchByKeyword("gmail");
    }
    @Test
    void getStudentsWithPagination_shouldReturnPaginatedStudents() {

        Student student1 = new Student();
        student1.setId(1L);
        student1.setName("Aman");
        student1.setEmail("aman@gmail.com");
        student1.setAge(22);

        Student student2 = new Student();
        student2.setId(2L);
        student2.setName("Rahul");
        student2.setEmail("rahul@gmail.com");
        student2.setAge(23);

        List<Student> students = List.of(student1, student2);

        when(studentRepository.findAll(any(Pageable.class)))
                .thenAnswer(invocation -> {
                    Pageable pageable = invocation.getArgument(0);
                    return new PageImpl<>(students, pageable, 5);
                });

        Page<StudentResponseDTO> result =
                studentService.getStudentsWithPagination(
                        1, 2, "name", "asc");

        assertEquals(2, result.getContent().size());
        assertEquals("Aman", result.getContent().get(0).getName());
        assertEquals("Rahul", result.getContent().get(1).getName());

        assertEquals(1, result.getNumber());
        assertEquals(2, result.getSize());
        assertEquals(5, result.getTotalElements());
        assertEquals(3, result.getTotalPages());

        verify(studentRepository).findAll(any(Pageable.class));
    }
    @Test
    void getStudentsWithPagination_shouldApplyDescendingSort() {

        when(studentRepository.findAll(any(Pageable.class)))
                .thenAnswer(invocation -> {
                    Pageable pageable = invocation.getArgument(0);

                    assertEquals(0, pageable.getPageNumber());
                    assertEquals(5, pageable.getPageSize());
                    assertEquals("age", pageable.getSort()
                            .getOrderFor("age").getProperty());
                    assertEquals(Sort.Direction.DESC,
                            pageable.getSort().getOrderFor("age").getDirection());

                    return Page.empty(pageable);
                });

        studentService.getStudentsWithPagination(0, 5, "age", "desc");

        verify(studentRepository).findAll(any(Pageable.class));
    }
    @Test
    void filterStudentsByAge_shouldReturnFilteredStudents() {

        Student student1 = new Student();
        student1.setId(1L);
        student1.setName("Aman");
        student1.setEmail("aman@gmail.com");
        student1.setAge(22);

        Student student2 = new Student();
        student2.setId(2L);
        student2.setName("Rahul");
        student2.setEmail("rahul@gmail.com");
        student2.setAge(24);

        List<Student> students = List.of(student1, student2);

        when(studentRepository.findByAgeBetween(
                eq(20), eq(25), any(Pageable.class)))
                .thenAnswer(invocation -> {
                    Pageable pageable = invocation.getArgument(2);
                    return new PageImpl<>(students, pageable, 2);
                });

        Page<StudentResponseDTO> result =
                studentService.filterStudentsByAge(
                        20, 25, 0, 2, "age", "asc");

        assertEquals(2, result.getContent().size());
        assertEquals("Aman", result.getContent().get(0).getName());
        assertEquals("Rahul", result.getContent().get(1).getName());

        assertEquals(0, result.getNumber());
        assertEquals(2, result.getSize());
        assertEquals(2, result.getTotalElements());

        verify(studentRepository).findByAgeBetween(
                eq(20), eq(25), any(Pageable.class));
    }
    @Test
    void searchStudentsByName_shouldReturnEmptyList_whenNoMatchFound() {

        when(studentRepository.findByNameContainingIgnoreCase("unknown"))
                .thenReturn(List.of());

        List<StudentResponseDTO> result =
                studentService.searchStudentsByName("unknown");

        assertTrue(result.isEmpty());

        verify(studentRepository)
                .findByNameContainingIgnoreCase("unknown");
    }
    @Test
    void searchStudentsByEmail_shouldReturnEmptyList_whenNoMatchFound() {

        when(studentRepository.findByEmailContainingIgnoreCase("unknown"))
                .thenReturn(List.of());

        List<StudentResponseDTO> result =
                studentService.searchStudentsByEmail("unknown");

        assertTrue(result.isEmpty());

        verify(studentRepository)
                .findByEmailContainingIgnoreCase("unknown");
    }
    @Test
    void searchStudentsByKeyword_shouldReturnEmptyList_whenNoMatchFound() {

        when(studentRepository.searchByKeyword("unknown"))
                .thenReturn(List.of());

        List<StudentResponseDTO> result =
                studentService.searchStudentsByKeyword("unknown");

        assertTrue(result.isEmpty());

        verify(studentRepository).searchByKeyword("unknown");
    }
}
