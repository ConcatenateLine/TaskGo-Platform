package com.taskgo.taskservice;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import com.taskgo.taskservice.infrastructure.rest.dto.CreateTaskRequestDto;
import com.taskgo.taskservice.domain.model.TaskPriority;
import com.taskgo.taskservice.domain.model.TaskProject;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TracingIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void shouldReturnTraceIdInResponseHeaders() {
        CreateTaskRequestDto request = new CreateTaskRequestDto();
        request.setTitle("Test Task");
        request.setDescription("Test Description");
        request.setUserId(1L);
        request.setPriority(TaskPriority.HIGH);
        request.setProject(TaskProject.PERSONAL);

        ResponseEntity<Void> response = restTemplate.postForEntity(
            "http://localhost:" + port + "/api/v1/tasks",
            request,
            Void.class
        );

        assertTrue(response.getHeaders().containsKey("X-Trace-Id"));
        String traceId = response.getHeaders().getFirst("X-Trace-Id");
        assertNotNull(traceId);
        assertFalse(traceId.isEmpty());
    }

    @Test
    void shouldPropagateTraceIdAcrossRequests() {
        CreateTaskRequestDto request = new CreateTaskRequestDto();
        request.setTitle("Test Task 2");
        request.setDescription("Test Description 2");
        request.setUserId(2L);
        request.setPriority(TaskPriority.MEDIUM);
        request.setProject(TaskProject.WORK);

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Trace-Id", "test-trace-id-123");
        HttpEntity<CreateTaskRequestDto> entity = new HttpEntity<>(request, headers);

        ResponseEntity<Void> response = restTemplate.exchange(
            "http://localhost:" + port + "/api/v1/tasks",
            HttpMethod.POST,
            entity,
            Void.class
        );

        assertTrue(response.getHeaders().containsKey("X-Trace-Id"));
    }
}
