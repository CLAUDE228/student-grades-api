package com.example.studentgrades;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudentGradesApiApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullFlow_createGrades_average_top10() throws Exception {
        Long courseId = createCourse("Math", "MATH101");
        Long studentId = createStudent("Aya", "Benali", "aya@school.com");
        createEnrollment(studentId, courseId);

        createGrade(17.5, studentId, courseId);
        createGrade(12.0, studentId, courseId);

        mockMvc.perform(get("/api/students/{id}/average", studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(studentId))
                .andExpect(jsonPath("$.average").value(14.75));

        mockMvc.perform(get("/api/students/top10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value(studentId))
                .andExpect(jsonPath("$[0].average").value(14.75));
    }

    @Test
    void uniqueEmail_isRejected() throws Exception {
        createStudent("Aya", "Benali", "test1@school.com");

        String body = """
                {
                  "firstName": "Nora",
                  "lastName": "Khalil",
                  "email": "test1@school.com",
                  "gender": "FEMALE",
                  "nationality": "Tunisie"
                }
                """;

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Email already used: test1@school.com"));
    }

    @Test
    void uniqueCourseCode_isRejected() throws Exception {
        createCourse("Math", "MATH102");

        String body = """
                {
                  "name": "Physics",
                  "code": "MATH102"
                }
                """;

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Course code already used: MATH102"));
    }

    private Long createStudent(String firstName, String lastName, String email) throws Exception {
        String body = """
                {
                  "firstName": "%s",
                  "lastName": "%s",
                  "email": "%s",
                  "gender": "FEMALE",
                  "nationality": "Maroc"
                }
                """.formatted(firstName, lastName, email);

        MvcResult result = mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn();

        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("id").asLong();
    }

    private Long createCourse(String name, String code) throws Exception {
        String body = """
                {
                  "name": "%s",
                  "code": "%s"
                }
                """.formatted(name, code);

        MvcResult result = mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn();

        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("id").asLong();
    }

    private void createGrade(double value, Long studentId, Long courseId) throws Exception {
        String body = """
                {
                  "value": %s,
                  "studentId": %d,
                  "courseId": %d
                }
                """.formatted(value, studentId, courseId);

        MvcResult result = mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn();

        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(node.get("value").asDouble()).isEqualTo(value);
    }

    private void createEnrollment(Long studentId, Long courseId) throws Exception {
        String body = """
                {
                  "studentId": %d,
                  "courseId": %d
                }
                """.formatted(studentId, courseId);

        mockMvc.perform(post("/api/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
    }
}

