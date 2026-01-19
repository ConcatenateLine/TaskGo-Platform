package com.taskgo.taskservice.infrastructure.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import com.taskgo.taskservice.domain.event.TaskCreatedEvent;
import com.taskgo.taskservice.domain.event.TaskUpdatedEvent;
import com.taskgo.taskservice.domain.event.TaskDeletedEvent;
import com.taskgo.taskservice.domain.port.event.TaskCreatedPublisherPort;
import com.taskgo.taskservice.domain.port.event.TaskUpdatedPublisherPort;
import com.taskgo.taskservice.domain.port.event.TaskDeletedPublisherPort;

import io.micrometer.tracing.Tracer;

@Component
public class RabbitTaskEventPublisher
    implements TaskCreatedPublisherPort, TaskUpdatedPublisherPort, TaskDeletedPublisherPort {
  private final RabbitTemplate rabbitTemplate;
  private final Tracer tracer;

  public RabbitTaskEventPublisher(RabbitTemplate rabbitTemplate, Tracer tracer) {
    this.rabbitTemplate = rabbitTemplate;
    this.tracer = tracer;
  }

  @Override
  public void publish(TaskCreatedEvent event) {
    String traceId = tracer.currentSpan() != null ? tracer.currentSpan().context().traceId() : null;
    rabbitTemplate.convertAndSend("task-exchange", "task-created", event, message -> {
      if (traceId != null) {
        message.getMessageProperties().setHeader("X-Trace-Id", traceId);
      }
      return message;
    });
  }

  @Override
  public void publish(TaskUpdatedEvent event) {
    String traceId = tracer.currentSpan() != null ? tracer.currentSpan().context().traceId() : null;
    rabbitTemplate.convertAndSend("task-exchange", "task-updated", event, message -> {
      if (traceId != null) {
        message.getMessageProperties().setHeader("X-Trace-Id", traceId);
      }
      return message;
    });
  }

  @Override
  public void publish(TaskDeletedEvent event) {
    String traceId = tracer.currentSpan() != null ? tracer.currentSpan().context().traceId() : null;
    rabbitTemplate.convertAndSend("task-exchange", "task-deleted", event, message -> {
      if (traceId != null) {
        message.getMessageProperties().setHeader("X-Trace-Id", traceId);
      }
      return message;
    });
  }
}
