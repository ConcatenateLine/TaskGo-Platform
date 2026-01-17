package com.taskgo.taskservice.application;

import com.taskgo.taskservice.domain.model.TaskId;
import com.taskgo.taskservice.domain.service.GetTaskUseCase;
import com.taskgo.taskservice.infrastructure.rest.dto.TaskResponse;
import com.taskgo.taskservice.infrastructure.rest.mapper.TaskMapper;
import org.springframework.stereotype.Service;

@Service
public class GetTaskHandler {
    private final GetTaskUseCase getTaskUseCase;

    public GetTaskHandler(GetTaskUseCase getTaskUseCase) {
        this.getTaskUseCase = getTaskUseCase;
    }

    public TaskResponse handle(Long id) {
        return TaskMapper.toTaskResponse(getTaskUseCase.execute(new TaskId(id)));
    }
}
