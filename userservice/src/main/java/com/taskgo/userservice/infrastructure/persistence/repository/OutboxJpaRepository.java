package com.taskgo.userservice.infrastructure.persistence.repository;

import com.taskgo.userservice.infrastructure.persistence.entity.OutboxEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface OutboxJpaRepository extends JpaRepository<OutboxEntity, UUID>, JpaSpecificationExecutor<OutboxEntity> {
    
    @Query("SELECT o FROM OutboxEntity o WHERE o.status = com.taskgo.userservice.infrastructure.persistence.entity.OutboxEntity.Status.FAILED ORDER BY o.createdAt ASC")
    List<OutboxEntity> findFailedEvents();
    
    @Query("SELECT o FROM OutboxEntity o WHERE o.status = com.taskgo.userservice.infrastructure.persistence.entity.OutboxEntity.Status.PENDING ORDER BY o.createdAt ASC")
    List<OutboxEntity> findPendingEvents();
    
    @Query("SELECT o FROM OutboxEntity o WHERE o.status = com.taskgo.userservice.infrastructure.persistence.entity.OutboxEntity.Status.FAILED AND o.retryCount < o.maxRetries AND o.nextRetryAt <= :now ORDER BY o.nextRetryAt ASC")
    List<OutboxEntity> findEventsForRetry(@Param("now") LocalDateTime now);
    
    @Query("SELECT o FROM OutboxEntity o WHERE o.createdAt BETWEEN :startDate AND :endDate ORDER BY o.createdAt ASC")
    List<OutboxEntity> findEventsByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(o) FROM OutboxEntity o WHERE o.status = com.taskgo.userservice.infrastructure.persistence.entity.OutboxEntity.Status.PENDING")
    int countPendingEvents();
    
    @Query("SELECT COUNT(o) FROM OutboxEntity o WHERE o.status = com.taskgo.userservice.infrastructure.persistence.entity.OutboxEntity.Status.FAILED")
    int countFailedEvents();
    
    @Modifying
    @Query("UPDATE OutboxEntity o SET o.status = com.taskgo.userservice.infrastructure.persistence.entity.OutboxEntity.Status.PROCESSED, o.processedAt = :processedAt WHERE o.id = :eventId")
    void markAsProcessed(@Param("eventId") UUID eventId, @Param("processedAt") LocalDateTime processedAt);
    
    @Modifying
    @Query("UPDATE OutboxEntity o SET o.retryCount = o.retryCount + 1, o.errorMessage = :errorMessage, o.nextRetryAt = :nextRetryAt WHERE o.id = :eventId")
    void incrementRetryCount(@Param("eventId") UUID eventId, @Param("errorMessage") String errorMessage, @Param("nextRetryAt") LocalDateTime nextRetryAt);
    
    @Modifying
    @Query("UPDATE OutboxEntity o SET o.status = com.taskgo.userservice.infrastructure.persistence.entity.OutboxEntity.Status.PENDING, o.retryCount = 0, o.errorMessage = NULL, o.nextRetryAt = NULL WHERE o.id = :eventId")
    void resetForRetry(@Param("eventId") UUID eventId);
    
    @Modifying
    @Query("UPDATE OutboxEntity o SET o.status = com.taskgo.userservice.infrastructure.persistence.entity.OutboxEntity.Status.FAILED, o.errorMessage = :errorMessage, o.processedAt = :processedAt WHERE o.id = :eventId")
    void markAsFailed(@Param("eventId") UUID eventId, @Param("errorMessage") String errorMessage, @Param("processedAt") LocalDateTime processedAt);
}