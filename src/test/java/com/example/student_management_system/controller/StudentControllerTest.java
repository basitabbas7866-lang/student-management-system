
package com.example.student_management_system.controller;

import com.example.student_management_system.service.StudentService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import com.example.student_management_system.dto.StudentResponseDTO;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.example.student_management_system.dto.StudentRequestDTO;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.mockito.Mockito.never;
@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @Test
    void getAllStudents_shouldReturn200() throws Exception {

        when(studentService.getAllStudents())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(studentService).getAllStudents();
    }
    @Test
    void getStudentById_shouldReturn200_whenStudentExists() throws Exception {

        StudentResponseDTO student = new StudentResponseDTO();

        student.setId(1L);
        student.setName("Rahul");
        student.setEmail("rahul@gmail.com");
        student.setAge(23);

        when(studentService.getStudentById(1L))
                .thenReturn(student);

        mockMvc.perform(get("/api/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Rahul"))
                .andExpect(jsonPath("$.email").value("rahul@gmail.com"))
                .andExpect(jsonPath("$.age").value(23));

        verify(studentService).getStudentById(1L);
    }
    @Test
    void addStudent_shouldReturn201_whenValidRequest() throws Exception {

        StudentResponseDTO student = new StudentResponseDTO();

        student.setId(1L);
        student.setName("Rahul");
        student.setEmail("rahul@gmail.com");
        student.setAge(23);

        when(studentService.addStudent(org.mockito.ArgumentMatchers.any(StudentRequestDTO.class)))
                .thenReturn(student);

        mockMvc.perform(post("/api/students")
                        .contentType("application/json")
                        .content("""
                            {
                                "name": "Rahul",
                                "email": "rahul@gmail.com",
                                "age": 23
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Rahul"))
                .andExpect(jsonPath("$.email").value("rahul@gmail.com"))
                .andExpect(jsonPath("$.age").value(23));

        verify(studentService).addStudent(
                org.mockito.ArgumentMatchers.any(StudentRequestDTO.class));
    }
    @Test
    void addStudent_shouldReturn400_whenNameIsEmpty() throws Exception {

        mockMvc.perform(post("/api/students")
                        .contentType("application/json")
                        .content("""
                            {
                                "name": "",
                                "email": "rahul@gmail.com",
                                "age": 23
                            }
                            """))
                .andExpect(status().isBadRequest());

        verify(studentService, never()).addStudent(
                org.mockito.ArgumentMatchers.any(StudentRequestDTO.class));
    }
    @Test
    void addStudent_shouldReturn400_whenEmailIsInvalid() throws Exception {

        mockMvc.perform(post("/api/students")
                        .contentType("application/json")
                        .content("""
                            {
                                "name": "Rahul",
                                "email": "invalid-email",
                                "age": 23
                            }
                            """))
                .andExpect(status().isBadRequest());

        verify(studentService, never()).addStudent(
                org.mockito.ArgumentMatchers.any(StudentRequestDTO.class));
    }
    @Test
    void updateStudent_shouldReturn200_whenStudentExists() throws Exception {

        StudentResponseDTO student = new StudentResponseDTO();

        student.setId(1L);
        student.setName("Rahul Updated");
        student.setEmail("rahul@gmail.com");
        student.setAge(24);

        when(studentService.updateStudent(
                org.mockito.ArgumentMatchers.eq(1L),
                org.mockito.ArgumentMatchers.any(StudentRequestDTO.class)))
                .thenReturn(student);

        mockMvc.perform(put("/api/students/1")
                        .contentType("application/json")
                        .content("""
                            {
                                "name": "Rahul Updated",
                                "email": "rahul@gmail.com",
                                "age": 24
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Rahul Updated"))
                .andExpect(jsonPath("$.email").value("rahul@gmail.com"))
                .andExpect(jsonPath("$.age").value(24));

        verify(studentService).updateStudent(
                org.mockito.ArgumentMatchers.eq(1L),
                org.mockito.ArgumentMatchers.any(StudentRequestDTO.class));
    }
    @Test
    void deleteStudent_shouldReturn204_whenStudentExists() throws Exception {

        mockMvc.perform(delete("/api/students/1"))
                .andExpect(status().isNoContent());

        verify(studentService).deleteStudent(1L);
    }
}
