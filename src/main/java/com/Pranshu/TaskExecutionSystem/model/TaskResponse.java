package com.Pranshu.TaskExecutionSystem.model;

public class TaskResponse {
    private String id;
    private TaskStatus status;

    public TaskResponse(String id, TaskStatus status) {
        this.id = id;
        this.status = status;
    }

    // getters

    public String getId() {
        return id;
    }

    public TaskStatus getStatus() {
        return status;
    }
}
