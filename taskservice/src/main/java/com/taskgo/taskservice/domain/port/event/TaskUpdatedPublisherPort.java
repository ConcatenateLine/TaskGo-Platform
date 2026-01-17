package com.taskgo.taskservice.domain.port.event;

import com.taskgo.taskservice.domain.event.TaskUpdatedEvent;

public interface TaskUpdatedPublisherPort {
  void publish(TaskUpdatedEvent event);
}

