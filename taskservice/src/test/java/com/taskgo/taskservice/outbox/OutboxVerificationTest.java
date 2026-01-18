package com.taskgo.taskservice.outbox;

import com.taskgo.taskservice.domain.model.TaskPriority;
import com.taskgo.taskservice.domain.model.TaskProject;
import com.taskgo.taskservice.domain.model.TaskStatus;
import com.taskgo.taskservice.infrastructure.repository.JpaOutboxRepository;
import com.taskgo.taskservice.infrastructure.repository.entity.OutboxEntity;
import com.taskgo.taskservice.infrastructure.rest.dto.CreateTaskRequestDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class OutboxVerificationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private JpaOutboxRepository outboxRepository;

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private com.taskgo.taskservice.domain.port.event.TaskCreatedPublisherPort createdPublisher;

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private com.taskgo.taskservice.domain.port.event.TaskUpdatedPublisherPort updatedPublisher;

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private com.taskgo.taskservice.domain.port.event.TaskDeletedPublisherPort deletedPublisher;

    @Test
    void shouldPopulateAndProcessOutboxWhenTaskCreated() {
        // 1. Create a task
        CreateTaskRequestDto request = new CreateTaskRequestDto();
        request.setTitle("Outbox Test Task");
        request.setDescription("Testing transactional outbox");
        request.setUserId(1L);
        request.setStatus(TaskStatus.TODO);
        request.setPriority(TaskPriority.MEDIUM);
        request.setProject(TaskProject.WORK);

        ResponseEntity<String> response = restTemplate.postForEntity("/api/v1/tasks", request, String.class);
        if (response.getStatusCode().isError()) {
            System.out.println("Error Body: " + response.getBody());
        }
        assertThat(response.getStatusCode()).isIn(HttpStatus.CREATED, HttpStatus.NO_CONTENT);

        // 2. Verify outbox entry exists and eventually becomes processed
        await().atMost(10, TimeUnit.SECONDS).untilAsserted(() -> {
            List<OutboxEntity> events = outboxRepository.findAll();
            assertThat(events).isNotEmpty();
            boolean anyProcessed = events.stream().anyMatch(OutboxEntity::isProcessed);
            assertThat(anyProcessed).isTrue();
        });
    }
}
