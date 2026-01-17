package com.taskgo.taskservice.domain.port.event;

import com.taskgo.taskservice.domain.event.TaskDeletedEvent;

public interface TaskDeletedPublisherPort {
    void publish(TaskDeletedEvent event);
}
