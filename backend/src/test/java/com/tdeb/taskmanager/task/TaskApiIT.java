package com.tdeb.taskmanager.task;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tdeb.taskmanager.auth.dto.AuthResponse;
import com.tdeb.taskmanager.auth.dto.LoginRequest;
import com.tdeb.taskmanager.auth.dto.RegisterRequest;
import com.tdeb.taskmanager.team.dto.CreateTeamRequest;
import com.tdeb.taskmanager.team.dto.TeamDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class TaskApiIT {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("app.security.jwt.secret", () -> "this-is-a-32-byte-minimum-secret-for-tests-123456");
        registry.add("app.security.jwt.expiration-ms", () -> "60000");
        registry.add("app.cors.allowed-origins", () -> "http://localhost:4200");
        registry.add("spring.profiles.active", () -> "test");
    }

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void fullFlow_registerCreateTeamCreateTaskListTask() throws Exception {
        String email = "it-" + System.nanoTime() + "@example.com";
        RegisterRequest reg = new RegisterRequest(email, "Integration User", "secret12");

        MvcResult regRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        AuthResponse auth = objectMapper.readValue(regRes.getResponse().getContentAsString(), AuthResponse.class);
        String bearer = "Bearer " + auth.token();

        MvcResult loginRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(email, "secret12"))))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(loginRes.getResponse().getContentAsString()).contains("token");

        CreateTeamRequest team = new CreateTeamRequest("IT Team", "Created by integration test");
        MvcResult teamRes = mockMvc.perform(post("/api/teams")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(team)))
                .andExpect(status().isOk())
                .andReturn();
        TeamDto teamDto = objectMapper.readValue(teamRes.getResponse().getContentAsString(), TeamDto.class);

        String taskBody = """
                {"teamId":"%s","title":"Task IT","description":"desc","status":"TODO","priority":"HIGH"}
                """.formatted(teamDto.id());
        MvcResult taskRes = mockMvc.perform(post("/api/tasks")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Task IT"))
                .andReturn();

        JsonNode taskNode = objectMapper.readTree(taskRes.getResponse().getContentAsString());
        assertThat(taskNode.get("id").asText()).isNotBlank();

        mockMvc.perform(get("/api/tasks").param("teamId", teamDto.id().toString())
                        .header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Task IT"));
    }

    @Test
    void unauthenticatedRequestReturns401() throws Exception {
        mockMvc.perform(get("/api/teams"))
                .andExpect(status().isUnauthorized());
    }
}
