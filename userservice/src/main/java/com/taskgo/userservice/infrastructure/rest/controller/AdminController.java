package com.taskgo.userservice.infrastructure.rest.controller;

import com.taskgo.userservice.application.service.AdminUserService;
import com.taskgo.userservice.application.service.OutboxReplayService;
import com.taskgo.userservice.domain.exception.UserNotFoundException;
import com.taskgo.userservice.infrastructure.rest.dto.OutboxStatusDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@Tag(name = "Admin Operations", description = "Administrative operations")
public class AdminController {
    
    private final OutboxReplayService outboxReplayService;
    private final AdminUserService adminUserService;
    
    public AdminController(OutboxReplayService outboxReplayService, AdminUserService adminUserService) {
        this.outboxReplayService = outboxReplayService;
        this.adminUserService = adminUserService;
    }
    
    @PostMapping("/users/{id}/activate")
    @Operation(summary = "Activate user", description = "Activate a suspended user account")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "User activated successfully"),
        @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @CircuitBreaker(name = "adminService", fallbackMethod = "adminOperationFallback")
    public ResponseEntity<Void> activateUser(@PathVariable String id) {
        try {
            adminUserService.activateUser(id);
            return ResponseEntity.ok().build();
        } catch (UserNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PostMapping("/users/{id}/suspend")
    @Operation(summary = "Suspend user", description = "Suspend a user account")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "User suspended successfully"),
        @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @CircuitBreaker(name = "adminService", fallbackMethod = "adminOperationFallback")
    public ResponseEntity<Void> suspendUser(@PathVariable String id) {
        try {
            adminUserService.suspendUser(id);
            return ResponseEntity.ok().build();
        } catch (UserNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PostMapping("/outbox/replay/failed")
    @Operation(summary = "Replay failed events", description = "Replay all failed outbox events")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Failed events replayed successfully")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @CircuitBreaker(name = "adminService", fallbackMethod = "adminOperationFallback")
    public ResponseEntity<Void> replayFailedEvents() {
        outboxReplayService.replayFailedEvents();
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/outbox/replay/{eventId}")
    @Operation(summary = "Replay specific event", description = "Replay a specific outbox event")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Event replayed successfully"),
        @ApiResponse(responseCode = "404", description = "Event not found")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @CircuitBreaker(name = "adminService", fallbackMethod = "adminOperationFallback")
    public ResponseEntity<Void> replaySpecificEvent(@PathVariable UUID eventId) {
        outboxReplayService.replayEvent(eventId.toString());
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/outbox/replay/date-range")
    @Operation(summary = "Replay events by date range", description = "Replay events within a date range")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Events replayed successfully")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @CircuitBreaker(name = "adminService", fallbackMethod = "adminOperationFallback")
    public ResponseEntity<Void> replayByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        outboxReplayService.replayEventsByDateRange(startDate, endDate);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/outbox/status")
    @Operation(summary = "Get outbox status", description = "Get current outbox processing status")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Status retrieved successfully")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @CircuitBreaker(name = "adminService", fallbackMethod = "adminOperationFallback")
    public ResponseEntity<OutboxStatusDto> getOutboxStatus() {
        int pendingEvents = outboxReplayService.getPendingEventCount();
        int failedEvents = outboxReplayService.getFailedEventCount();
        boolean healthy = outboxReplayService.isHealthy();
        
        OutboxStatusDto status = new OutboxStatusDto(pendingEvents, failedEvents, healthy);
        return ResponseEntity.ok(status);
    }
    
    // Fallback method
    public ResponseEntity<Void> adminOperationFallback(Object... params) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }
}