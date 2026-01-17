package com.taskgo.taskservice.infrastructure.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageImpl;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import com.taskgo.taskservice.domain.model.TaskId;
import com.taskgo.taskservice.domain.model.UserId;
import com.taskgo.taskservice.domain.model.TaskTitle;
import com.taskgo.taskservice.domain.model.TaskDescription;

import com.taskgo.taskservice.domain.model.Task;
import com.taskgo.taskservice.domain.model.TaskPriority;
import com.taskgo.taskservice.domain.model.TaskProject;
import com.taskgo.taskservice.domain.model.TaskStatus;
import com.taskgo.taskservice.domain.port.repository.TaskReadRepository;
import com.taskgo.taskservice.infrastructure.repository.entity.TaskEntity;
import com.taskgo.taskservice.domain.model.TaskCriteria;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;

@Repository
public class JpaTaskReadRepositoryAdapter implements TaskReadRepository {
  private final SpringDataTaskRepository repository;

  public JpaTaskReadRepositoryAdapter(SpringDataTaskRepository repository) {
    this.repository = repository;
  }

  @Override
  public Optional<Task> findById(TaskId id) {
    return Optional.ofNullable(id)
        .map(TaskId::value)
        .flatMap(repository::findById)
        .map(this::toDomain);
  }

  @Override
  @SuppressWarnings("null")
  public Page<Task> findByCriteria(TaskCriteria criteria, Pageable pageable) {
    Specification<TaskEntity> spec = (root, query, cb) -> {
      List<Predicate> predicates = new ArrayList<>();

      if (criteria.userId() != null) {
        predicates.add(cb.equal(root.get("userId"), criteria.userId().value()));
      }
      if (criteria.title() != null) {
        predicates.add(cb.equal(root.get("title"), criteria.title()));
      }
      if (criteria.description() != null) {
        predicates.add(cb.equal(root.get("description"), criteria.description()));
      }
      if (criteria.priority() != null) {
        predicates.add(cb.equal(root.get("priority"), criteria.priority().name()));
      }
      if (criteria.status() != null) {
        predicates.add(cb.equal(root.get("status"), criteria.status().name()));
      }
      if (criteria.project() != null) {
        predicates.add(cb.equal(root.get("project"), criteria.project().name()));
      }
      if (criteria.createdAt() != null) {
        predicates.add(cb.equal(root.get("createdAt"), criteria.createdAt()));
      }
      if (criteria.updatedAt() != null) {
        predicates.add(cb.equal(root.get("updatedAt"), criteria.updatedAt()));
      }

      return cb.and(predicates.toArray(new Predicate[0]));
    };

    Page<TaskEntity> entities = repository.findAll(spec, pageable);
    List<Task> domainTasks = entities.getContent().stream()
        .map(this::toDomain)
        .toList();

    return new PageImpl<>(domainTasks, pageable, entities.getTotalElements());
  }

  private Task toDomain(TaskEntity entity) {
    return new Task(
        new TaskId(entity.getId()),
        new TaskTitle(entity.getTitle()),
        new TaskDescription(entity.getDescription()),
        new UserId(entity.getUserId()),
        TaskStatus.valueOf(entity.getStatus()),
        TaskPriority.valueOf(entity.getPriority()),
        TaskProject.valueOf(entity.getProject()),
        entity.getCreatedAt(),
        entity.getUpdatedAt(),
        entity.getVersion());
  }
}
