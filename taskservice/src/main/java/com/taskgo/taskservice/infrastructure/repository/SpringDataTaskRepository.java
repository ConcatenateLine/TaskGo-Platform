package com.taskgo.taskservice.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.taskgo.taskservice.infrastructure.repository.entity.TaskEntity;

public interface SpringDataTaskRepository
        extends JpaRepository<TaskEntity, Long>, JpaSpecificationExecutor<TaskEntity> {
}
