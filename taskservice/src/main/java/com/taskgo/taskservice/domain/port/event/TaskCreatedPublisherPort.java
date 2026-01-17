package com.taskgo.taskservice.domain.port.event;

import com.taskgo.taskservice.domain.event.TaskCreatedEvent;

public interface TaskCreatedPublisherPort {
  void publish(TaskCreatedEvent event);
}

