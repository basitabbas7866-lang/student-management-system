package com.example.student_management_system.service;

import org.springframework.stereotype.Service;

import com.example.student_management_system.repository.StudentRepository;

import com.example.student_management_system.entity.Student;
import java.util.List;

import com.example.student_management_system.exception.StudentNotFoundException;

import com.example.student_management_system.dto.StudentRequestDTO;
import com.example.student_management_system.dto.StudentResponseDTO;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

import org.springframework.data.domain.Sort;

import com.example.student_management_system.exception.DuplicateEmailException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class StudentService {
    private static final Logger logger =
            LoggerFactory.getLogger(StudentService.class);
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    private StudentResponseDTO convertToResponseDTO(Student student) {

        StudentResponseDTO responseDTO = new StudentResponseDTO();

        responseDTO.setId(student.getId());
        responseDTO.setName(student.getName());
        responseDTO.setEmail(student.getEmail());
        responseDTO.setAge(student.getAge());

        return responseDTO;
    }

    private Student convertToEntity(StudentRequestDTO requestDTO) {

        Student student = new Student();

        student.setName(requestDTO.getName());
        student.setEmail(requestDTO.getEmail());
        student.setAge(requestDTO.getAge());

        return student;
    }

    public List<StudentResponseDTO> getAllStudents() {
        List<Student> students = studentRepository.findAll();
        return students.stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    public List<StudentResponseDTO> searchStudentsByName(String name) {

        List<Student> students =
                studentRepository.findByNameContainingIgnoreCase(name);

        return students.stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    public List<StudentResponseDTO> searchStudentsByEmail(String email) {

        List<Student> students =
                studentRepository.findByEmailContainingIgnoreCase(email);

        return students.stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    public List<StudentResponseDTO> searchStudentsByKeyword(String keyword) {

        List<Student> students =
                studentRepository.searchByKeyword(keyword);

        return students.stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    public Page<StudentResponseDTO> getStudentsWithPagination(
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Student> studentPage =
                studentRepository.findAll(pageable);

        return studentPage.map(this::convertToResponseDTO);
    }

    public StudentResponseDTO getStudentById(Long id) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Student not found with ID: {}", id);

                    return new StudentNotFoundException(
                            "Student not found with id: " + id
                    );
                });

        return convertToResponseDTO(student);
    }

    public StudentResponseDTO addStudent(StudentRequestDTO requestDTO) {
        logger.info("Creating a new student with email: {}", requestDTO.getEmail());
        if (studentRepository.existsByEmail(requestDTO.getEmail())) {
            throw new DuplicateEmailException("Email already exists");
        }
        Student student = convertToEntity(requestDTO);
        Student savedStudent = studentRepository.save(student);
        return convertToResponseDTO(savedStudent);
    }

    public Page<StudentResponseDTO> filterStudentsByAge(
            Integer minAge,
            Integer maxAge,
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Student> studentPage =
                studentRepository.findByAgeBetween(
                        minAge, maxAge, pageable
                );

        return studentPage.map(this::convertToResponseDTO);
    }

    public StudentResponseDTO updateStudent(Long id, StudentRequestDTO requestDTO) {
        logger.info("Updating student with ID: {}", id);

        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(
                        "Student not found with id: " + id
                ));

        if (studentRepository.existsByEmailAndIdNot(
                requestDTO.getEmail(), id)) {

            throw new DuplicateEmailException("Email already exists");
        }

        existingStudent.setName(requestDTO.getName());
        existingStudent.setEmail(requestDTO.getEmail());
        existingStudent.setAge(requestDTO.getAge());

        Student updatedStudent = studentRepository.save(existingStudent);

        return convertToResponseDTO(updatedStudent);
    }
    public void deleteStudent(Long id) {
        logger.info("Deleting student with ID: {}", id);

        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(
                        "Student not found with id: " + id
                ));

        studentRepository.delete(existingStudent);
    }
}
