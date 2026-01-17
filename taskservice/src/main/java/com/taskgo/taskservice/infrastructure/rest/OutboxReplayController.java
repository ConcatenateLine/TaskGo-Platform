package com.taskgo.taskservice.infrastructure.rest;

import com.taskgo.taskservice.application.OutboxReplayService;
import com.taskgo.taskservice.infrastructure.repository.JpaOutboxRepository;
import com.taskgo.taskservice.infrastructure.repository.entity.OutboxEntity;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/admin/outbox")
@Tag(name = "Outbox Admin")
public class OutboxReplayController {

    private static final Logger log = LoggerFactory.getLogger(OutboxReplayController.class);
    
    private final OutboxReplayService replayService;
    private final JpaOutboxRepository outboxRepository;

    public OutboxReplayController(OutboxReplayService replayService, JpaOutboxRepository outboxRepository) {
        this.replayService = replayService;
        this.outboxRepository = outboxRepository;
    }

    @PostMapping("/replay/failed")
    @Operation(summary = "Replay failed events", description = "Replays all failed events")
    public ResponseEntity<Map<String, Object>> replayFailedEvents() {
        log.info("Admin request to replay all failed events");
        
        int successCount = replayService.replayFailedEvents();
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Failed events replay initiated");
        response.put("successCount", successCount);
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/replay/{id}")
    @Operation(summary = "Replay event by ID", description = "Replays a specific event by its ID")
    public ResponseEntity<Map<String, Object>> replayEventById(@PathVariable Long id) {
        log.info("Admin request to replay event {}", id);
        
        boolean success = replayService.replayEventById(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("eventId", id);
        response.put("success", success);
        response.put("message", success ? "Event replayed successfully" : "Event replay failed");
        response.put("timestamp", LocalDateTime.now());
        
        return success ? ResponseEntity.ok(response) : ResponseEntity.badRequest().body(response);
    }

    @PostMapping("/replay/reset/{id}")
    @Operation(summary = "Reset retry count", description = "Resets the retry count for a specific event")
    public ResponseEntity<Map<String, Object>> resetRetryCount(@PathVariable Long id) {
        log.info("Admin request to reset retry count for event {}", id);
        
        try {
            boolean success = replayService.resetRetryCount(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("eventId", id);
            response.put("success", success);
            response.put("message", "Retry count reset successfully");
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("eventId", id);
            response.put("success", false);
            response.put("message", e.getMessage());
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/replay/date-range")
    @Operation(summary = "Replay events by date range", description = "Replays events within a specified date range")
    public ResponseEntity<Map<String, Object>> replayEventsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        log.info("Admin request to replay events from {} to {}", startDate, endDate);
        
        int successCount = replayService.replayEventsByDateRange(startDate, endDate);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Date range replay initiated");
        response.put("startDate", startDate);
        response.put("endDate", endDate);
        response.put("successCount", successCount);
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status")
    @Operation(summary = "Get outbox status", description = "Retrieves the status of all outbox events")
    public ResponseEntity<Map<String, Object>> getOutboxStatus() {
        log.info("Admin request for outbox status");
        
        long totalEvents = outboxRepository.count();
        long pendingEvents = outboxRepository.findByStatus("PENDING").size();
        long processingEvents = outboxRepository.findByStatus("PROCESSING").size();
        long successEvents = outboxRepository.findByStatus("SUCCESS").size();
        long failedEvents = outboxRepository.findByStatus("FAILED").size();
        
        Map<String, Object> response = new HashMap<>();
        response.put("totalEvents", totalEvents);
        response.put("pendingEvents", pendingEvents);
        response.put("processingEvents", processingEvents);
        response.put("successEvents", successEvents);
        response.put("failedEvents", failedEvents);
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/events")
    @Operation(summary = "Get outbox events", description = "Retrieves outbox events with optional status filter")
    public ResponseEntity<Map<String, Object>> getOutboxEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) String status) {
        
        log.info("Admin request for outbox events with status {}", status);
        
        List<OutboxEntity> events;
        if (status != null && !status.isEmpty()) {
            events = outboxRepository.findByStatus(status);
        } else {
            events = outboxRepository.findAll();
        }
        
        // Simple pagination
        int startIndex = page * size;
        int endIndex = Math.min(startIndex + size, events.size());
        List<OutboxEntity> paginatedEvents = events.subList(startIndex, endIndex);
        
        Map<String, Object> response = new HashMap<>();
        response.put("events", paginatedEvents);
        response.put("currentPage", page);
        response.put("pageSize", size);
        response.put("totalElements", events.size());
        response.put("totalPages", (int) Math.ceil((double) events.size() / size));
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(response);
    }
}
