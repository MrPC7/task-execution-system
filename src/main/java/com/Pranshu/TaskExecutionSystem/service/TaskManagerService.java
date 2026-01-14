//REST APIs only

package com.Pranshu.TaskExecutionSystem.service;

import com.Pranshu.TaskExecutionSystem.model.TaskRequest;
import com.Pranshu.TaskExecutionSystem.model.TaskStatus;
import com.Pranshu.TaskExecutionSystem.model.TaskWrapper;
import org.springframework.stereotype.Service;

import java.util.concurrent.*;

@Service
public class TaskManagerService {
    private final ExecutorService executorService;

    private final BlockingQueue<TaskWrapper> taskQueue;

    private final ConcurrentHashMap<String, TaskWrapper> taskStore = new ConcurrentHashMap<>();

    public TaskManagerService(ExecutorService executorService, BlockingQueue<TaskWrapper> taskQueue) {
        this.executorService = executorService;
        this.taskQueue = taskQueue;
    }

    public CompletableFuture<TaskStatus> submitTask(TaskRequest taskRequest){
        if(taskStore.containsKey(taskRequest.getId())){
            throw new IllegalArgumentException("Duplicate Task ID:"+ taskRequest.getId());
        }

        TaskWrapper taskWrapper=new TaskWrapper(
                taskRequest.getId(),
                taskRequest.getTime()
        );

        taskStore.put(taskWrapper.getId(), taskWrapper);
        taskQueue.offer(taskWrapper);

        Future<?> future = executorService.submit(()->executeTask(taskWrapper));
        taskWrapper.setFuture(future);

        return taskWrapper.getCompletableFuture();
    }
    private void executeTask(TaskWrapper task) {

        if (!task.getStatus()
                .compareAndSet(TaskStatus.QUEUED, TaskStatus.RUNNING)) {
            return;
        }

        try {
            TimeUnit.SECONDS.sleep(task.getTime());

            task.getStatus().set(TaskStatus.DONE);
            task.getCompletableFuture().complete(TaskStatus.DONE);

        } catch (InterruptedException e) {
            task.getStatus().set(TaskStatus.STOPPED);
            task.getCompletableFuture().complete(TaskStatus.STOPPED);
            Thread.currentThread().interrupt();
        }
    }

    public TaskStatus getStatus(String taskId) {
        TaskWrapper taskWrapper = taskStore.get(taskId);
        if (taskWrapper == null) return TaskStatus.DONE;
        return taskWrapper.getStatus().get();
    }

    public TaskStatus stopTask(String taskId) {
        TaskWrapper taskWrapper = taskStore.get(taskId);
        if(taskWrapper==null) return TaskStatus.DONE;

        // If task is queued
        if(taskWrapper.getStatus().compareAndSet(TaskStatus.QUEUED, TaskStatus.STOPPED)){
            taskQueue.remove(taskWrapper);
            taskWrapper.getCompletableFuture().complete(TaskStatus.STOPPED);
            return TaskStatus.STOPPED;
        }
        // If task is running
        if (taskWrapper.getStatus().compareAndSet(TaskStatus.RUNNING, TaskStatus.STOPPED)) {
            taskWrapper.getFuture().cancel(true); // interrupt thread
            return TaskStatus.STOPPED;
        }
        return taskWrapper.getStatus().get();
    }
}
