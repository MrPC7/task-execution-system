package com.Pranshu.TaskExecutionSystem.controller;

import com.Pranshu.TaskExecutionSystem.model.TaskRequest;
import com.Pranshu.TaskExecutionSystem.model.TaskResponse;
import com.Pranshu.TaskExecutionSystem.model.TaskStatus;
import com.Pranshu.TaskExecutionSystem.service.TaskManagerService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/")
public class TaskController {
    private final TaskManagerService taskManagerService;

    public TaskController(TaskManagerService taskManagerService) {
        this.taskManagerService = taskManagerService;
    }

    @PatchMapping("/queueTask")
    public TaskResponse queueTask(@RequestBody TaskRequest taskRequest)
        throws Exception{
        TaskStatus taskStatus = taskManagerService.submitTask(taskRequest).get();

        return new TaskResponse(taskRequest.getId(), taskStatus);
    }

    @PostMapping("/checkStatus")
    public TaskResponse checkStatus(@RequestBody Map<String, String> request) {

        String taskId = request.get("id");
        TaskStatus status = taskManagerService.getStatus(taskId);

        return new TaskResponse(taskId, status);
    }

    @PostMapping("/stopTask")
    public TaskResponse stopTask(@RequestBody Map<String, String> request) {

        String taskId = request.get("id");
        TaskStatus status = taskManagerService.stopTask(taskId);

        return new TaskResponse(taskId, status);
    }
}
