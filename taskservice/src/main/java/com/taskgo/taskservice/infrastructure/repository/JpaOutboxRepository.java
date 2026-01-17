package com.taskgo.taskservice.infrastructure.repository;

import com.taskgo.taskservice.infrastructure.repository.entity.OutboxEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface JpaOutboxRepository extends JpaRepository<OutboxEntity, Long> {
    List<OutboxEntity> findByProcessedFalse();
    
    List<OutboxEntity> findByStatus(String status);
    
    List<OutboxEntity> findByStatusAndNextRetryAtBefore(String status, LocalDateTime dateTime);
    
    List<OutboxEntity> findByRetryCountLessThan(int maxRetryCount);
    
    @Modifying
    @Query("UPDATE OutboxEntity o SET o.status = :status, o.nextRetryAt = :nextRetryAt WHERE o.id = :id")
    int updateStatusAndNextRetryAt(@Param("id") Long id, @Param("status") String status, @Param("nextRetryAt") LocalDateTime nextRetryAt);
    
    @Modifying
    @Query("UPDATE OutboxEntity o SET o.retryCount = 0, o.status = 'PENDING', o.nextRetryAt = null WHERE o.id = :id")
    int resetRetryCount(@Param("id") Long id);
}
