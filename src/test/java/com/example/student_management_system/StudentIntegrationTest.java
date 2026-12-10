
package com.example.student_management_system;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void addStudentAndSearch_shouldWorkWithDatabase() throws Exception {

        // Step 1: Add a student
        mockMvc.perform(post("/api/students")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Integration Rahul",
                                    "email": "integration.rahul@example.com",
                                    "age": 23
                                }
                                """))
                .andExpect(status().isCreated());

        // Step 2: Search for the student in the database
        mockMvc.perform(get("/api/students/search/email")
                        .param("email", "integration.rahul@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Integration Rahul"))
                .andExpect(jsonPath("$[0].email")
                        .value("integration.rahul@example.com"));
    }

    @Test
    void addStudent_shouldReturn409_whenEmailAlreadyExists() throws Exception {

        String studentJson = """
            {
                "name": "Rahul",
                "email": "duplicate@example.com",
                "age": 23
            }
            """;

        // First request should succeed
        mockMvc.perform(post("/api/students")
                        .contentType(APPLICATION_JSON)
                        .content(studentJson))
                .andExpect(status().isCreated());

        // Second request with the same email should fail
        mockMvc.perform(post("/api/students")
                        .contentType(APPLICATION_JSON)
                        .content(studentJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email already exists"));
    }

    @Test
    void updateAndDeleteStudent_shouldWorkWithDatabase() throws Exception {

        // 1. Create student
        String createJson = """
            {
                "name": "Integration Aman",
                "email": "aman.integration@example.com",
                "age": 22
            }
            """;

        String response = mockMvc.perform(post("/api/students")
                        .contentType(APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // 2. Extract generated student ID
        ObjectMapper objectMapper = new ObjectMapper();

        long studentId = objectMapper.readTree(response)
                .get("id")
                .asLong();

        // 3. Update student
        String updateJson = """
            {
                "name": "Integration Aman Updated",
                "email": "aman.integration@example.com",
                "age": 24
            }
            """;

        mockMvc.perform(put("/api/students/" + studentId)
                        .contentType(APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name")
                        .value("Integration Aman Updated"))
                .andExpect(jsonPath("$.age").value(24));

        // 4. Delete student
        mockMvc.perform(delete("/api/students/" + studentId))
                .andExpect(status().isNoContent());

        // 5. Verify student no longer exists
        mockMvc.perform(get("/api/students/" + studentId))
                .andExpect(status().isNotFound());
    }

}
