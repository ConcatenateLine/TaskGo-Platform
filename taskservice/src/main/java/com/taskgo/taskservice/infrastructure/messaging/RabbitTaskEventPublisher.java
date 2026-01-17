package com.taskgo.taskservice.infrastructure.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import com.taskgo.taskservice.domain.event.TaskCreatedEvent;
import com.taskgo.taskservice.domain.event.TaskUpdatedEvent;
import com.taskgo.taskservice.domain.event.TaskDeletedEvent;
import com.taskgo.taskservice.domain.port.event.TaskCreatedPublisherPort;
import com.taskgo.taskservice.domain.port.event.TaskUpdatedPublisherPort;
import com.taskgo.taskservice.domain.port.event.TaskDeletedPublisherPort;

@Component
public class RabbitTaskEventPublisher
    implements TaskCreatedPublisherPort, TaskUpdatedPublisherPort, TaskDeletedPublisherPort {
  private final RabbitTemplate rabbitTemplate;

  public RabbitTaskEventPublisher(RabbitTemplate rabbitTemplate) {
    this.rabbitTemplate = rabbitTemplate;
  }

  @Override
  public void publish(TaskCreatedEvent event) {
    rabbitTemplate.convertAndSend("task-exchange", "task-created", event);
  }

  @Override
  public void publish(TaskUpdatedEvent event) {
    rabbitTemplate.convertAndSend("task-exchange", "task-updated", event);
  }

  @Override
  public void publish(TaskDeletedEvent event) {
    rabbitTemplate.convertAndSend("task-exchange", "task-deleted", event);
  }
}
