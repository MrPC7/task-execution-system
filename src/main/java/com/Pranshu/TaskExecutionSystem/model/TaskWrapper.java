package com.Pranshu.TaskExecutionSystem.model;


import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReference;

public class TaskWrapper {

    private final String id;
    private final int time;

    private final AtomicReference<TaskStatus> status = new AtomicReference<>(TaskStatus.QUEUED);  //thread-safe state
    private Future<?> future;        //stop a running task
    private final CompletableFuture<TaskStatus> completableFuture = new CompletableFuture<>();     //unblock the API

    public TaskWrapper(String id, int time) {
        this.id = id;
        this.time = time;
    }

    public String getId() {
        return id;
    }

    public int getTime() {
        return time;
    }

    public AtomicReference<TaskStatus> getStatus() {
        return status;
    }

    public Future<?> getFuture() {
        return future;
    }

    public void setFuture(Future<?> future) {
        this.future = future;
    }

    //getter return task  TaskStatus type
    public CompletableFuture<TaskStatus> getCompletableFuture() {
        return completableFuture;
    }

}
