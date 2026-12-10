package com.example.student_management_system.controller;

import org.springframework.web.bind.annotation.RestController;

import com.example.student_management_system.service.StudentService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.example.student_management_system.entity.Student;
import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.DeleteMapping;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.example.student_management_system.dto.StudentRequestDTO;
import com.example.student_management_system.dto.StudentResponseDTO;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Pattern;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import com.example.student_management_system.exception.ErrorResponse;
import com.example.student_management_system.exception.ValidationErrorResponse;

@Tag(name = "Student Management",
        description = "APIs for managing student records")

@Validated
@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @Operation(
            summary = "Get students with pagination",
            description = "Retrieves students page by page with configurable sorting"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Page retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid pagination or sorting parameters",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })

    @GetMapping("/page")
    public ResponseEntity<Page<StudentResponseDTO>> getStudentsWithPagination(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "5") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "id")
            @Pattern(regexp = "id|name|email|age",
                    message = "sortBy must be id, name, email, or age")
            String sortBy,
            @RequestParam(defaultValue = "asc")
            @Pattern(regexp = "(?i)(asc|desc)",
                    message = "direction must be asc or desc")
            String direction) {

        Page<StudentResponseDTO> students =
                studentService.getStudentsWithPagination(
                        page, size, sortBy, direction
                );

        return ResponseEntity.ok(students);
    }
    @Operation(
            summary = "Get all students",
            description = "Retrieves a list of all registered students"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Students retrieved successfully"
            )
    })
    @GetMapping
    public ResponseEntity<List<StudentResponseDTO>> getAllStudents() {
        List<StudentResponseDTO> students = studentService.getAllStudents();
        return ResponseEntity.ok(students);
    }

    @Operation(
            summary = "Get student by ID",
            description = "Retrieves a student using their unique ID"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Student retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student not found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<StudentResponseDTO> getStudentById(
            @PathVariable Long id) {

        StudentResponseDTO student = studentService.getStudentById(id);

        return ResponseEntity.ok(student);
    }

    @Operation(
            summary = "Search students by name",
            description = "Finds students whose names match the provided search term"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Search completed successfully"
    )
    @GetMapping("/search")
    public ResponseEntity<List<StudentResponseDTO>> searchStudentsByName(
            @RequestParam String name) {

        List<StudentResponseDTO> students =
                studentService.searchStudentsByName(name);

        return ResponseEntity.ok(students);
    }

    @Operation(
            summary = "Search students by email",
            description = "Finds students using an email search term"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Search completed successfully"
    )

    @GetMapping("/search/email")
    public ResponseEntity<List<StudentResponseDTO>> searchStudentsByEmail(
            @RequestParam String email) {

        List<StudentResponseDTO> students =
                studentService.searchStudentsByEmail(email);

        return ResponseEntity.ok(students);
    }

    @Operation(
            summary = "Search students by keyword",
            description = "Searches student records using a keyword"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Search completed successfully"
    )

    @GetMapping("/search/keyword")
    public ResponseEntity<List<StudentResponseDTO>> searchStudentsByKeyword(
            @RequestParam String keyword) {

        List<StudentResponseDTO> students =
                studentService.searchStudentsByKeyword(keyword);

        return ResponseEntity.ok(students);
    }

    @Operation(
            summary = "Filter students by age",
            description = "Retrieves students within a specified age range with pagination and sorting"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Students filtered successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid age range or request parameters",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })

    @GetMapping("/filter")
    public ResponseEntity<Page<StudentResponseDTO>> filterStudentsByAge(
            @RequestParam @Min(1) @Max(100) Integer minAge,
            @RequestParam @Min(1) @Max(100) Integer maxAge,

            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "5") @Min(1) @Max(100) int size,

            @RequestParam(defaultValue = "name")
            @Pattern(regexp = "id|name|email|age",
                    message = "sortBy must be id, name, email, or age")
            String sortBy,

            @RequestParam(defaultValue = "asc")
            @Pattern(regexp = "(?i)(asc|desc)",
                    message = "direction must be asc or desc")
            String direction) {

        if (minAge > maxAge) {
            throw new IllegalArgumentException(
                    "minAge cannot be greater than maxAge"
            );
        }

        Page<StudentResponseDTO> students =
                studentService.filterStudentsByAge(
                        minAge, maxAge, page, size, sortBy, direction
                );

        return ResponseEntity.ok(students);
    }

    @Operation(
            summary = "Add a new student",
            description = "Registers a new student in the database"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Student created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid student details",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ValidationErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Email already exists",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @PostMapping
    public ResponseEntity<StudentResponseDTO> addStudent(
            @Valid @RequestBody StudentRequestDTO requestDTO) {

        StudentResponseDTO savedStudent = studentService.addStudent(requestDTO);

        return new ResponseEntity<>(savedStudent, HttpStatus.CREATED);
    }

    @Operation(
            summary = "Update student",
            description = "Updates an existing student's information using their ID"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Student updated successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid student details",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ValidationErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student not found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Email already exists",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })

    @PutMapping("/{id}")
    public ResponseEntity<StudentResponseDTO> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentRequestDTO requestDTO) {

        StudentResponseDTO updatedStudent =
                studentService.updateStudent(id, requestDTO);

        return ResponseEntity.ok(updatedStudent);
    }

    @Operation(
            summary = "Delete student",
            description = "Deletes a student record using their unique ID"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Student deleted successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student not found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

}
