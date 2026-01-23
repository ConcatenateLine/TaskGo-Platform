package com.taskgo.userservice.infrastructure.rest.dto;

import java.time.LocalDateTime;

public class OutboxStatusDto {
    private int pendingEvents;
    private int failedEvents;
    private boolean healthy;
    private LocalDateTime lastChecked;
    
    public OutboxStatusDto(int pendingEvents, int failedEvents, boolean healthy) {
        this.pendingEvents = pendingEvents;
        this.failedEvents = failedEvents;
        this.healthy = healthy;
        this.lastChecked = LocalDateTime.now();
    }
    
    public int getPendingEvents() {
        return pendingEvents;
    }
    
    public void setPendingEvents(int pendingEvents) {
        this.pendingEvents = pendingEvents;
    }
    
    public int getFailedEvents() {
        return failedEvents;
    }
    
    public void setFailedEvents(int failedEvents) {
        this.failedEvents = failedEvents;
    }
    
    public boolean isHealthy() {
        return healthy;
    }
    
    public void setHealthy(boolean healthy) {
        this.healthy = healthy;
    }
    
    public LocalDateTime getLastChecked() {
        return lastChecked;
    }
    
    public void setLastChecked(LocalDateTime lastChecked) {
        this.lastChecked = lastChecked;
    }
}
