package com.taskgo.taskservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

@SpringBootTest
@AutoConfigureMockMvc
class ApiVerificationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    @Test
    @SuppressWarnings("null")
    void shouldReturnConflictWhenVersionMismatch() throws Exception {
        // 1. Create a task first
        com.taskgo.taskservice.infrastructure.rest.dto.CreateTaskRequestDto createRequest = new com.taskgo.taskservice.infrastructure.rest.dto.CreateTaskRequestDto();
        createRequest.setUserId(1L);
        createRequest.setTitle("Original Task");
        createRequest.setStatus(com.taskgo.taskservice.domain.model.TaskStatus.TODO);
        createRequest.setPriority(com.taskgo.taskservice.domain.model.TaskPriority.MEDIUM);
        createRequest.setProject(com.taskgo.taskservice.domain.model.TaskProject.WORK);

        mockMvc.perform(post("/api/v1/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isNoContent());

        // 2. Try to update it with the wrong version
        com.taskgo.taskservice.infrastructure.rest.dto.UpdateTaskRequestDto updateRequest = new com.taskgo.taskservice.infrastructure.rest.dto.UpdateTaskRequestDto();
        updateRequest.setUserId(1L);
        updateRequest.setTitle("Conflict Test");
        updateRequest.setVersion(99L); // Wrong version

        mockMvc.perform(put("/api/v1/tasks/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("https://api.taskgo.com/errors/concurrent-update"))
                .andExpect(jsonPath("$.title").value("Concurrent Update Conflict"));
    }

    @Test
    @SuppressWarnings("null")
    void shouldExposeOpenApiDocs() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists())
                .andExpect(jsonPath("$.info.title").value("TaskGo API"));
    }

    @Test
    @SuppressWarnings("null")
    void shouldReturnProblemDetailOnError() throws Exception {
        // Requesting a non-existent task to trigger 404
        mockMvc.perform(get("/api/v1/tasks/999999")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("https://api.taskgo.com/errors/task-not-found"))
                .andExpect(jsonPath("$.title").value("Task Not Found"))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @SuppressWarnings("null")
    void shouldReturnNoContentWhenTaskDeleted() throws Exception {
        mockMvc.perform(delete("/api/v1/tasks/1"))
                .andExpect(status().isNoContent());
    }
}
