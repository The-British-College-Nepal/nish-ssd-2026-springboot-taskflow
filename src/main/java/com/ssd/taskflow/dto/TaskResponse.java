package com.ssd.taskflow.dto;

import com.ssd.taskflow.model.Task;
import com.ssd.taskflow.model.TaskStatus;
import java.time.LocalDate;

/**
 * Outgoing DTO for Task responses.
 * Always return DTOs (never raw @Entity objects) to avoid leaking internal fields
 * or triggering LazyInitializationException / JSON infinite recursion.
 */
public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        LocalDate dueDate,
        String assignedTo,
        Long projectId
) {
    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getDueDate(),
                task.getAssignedTo(),
                task.getProject() != null ? task.getProject().getId() : null
        );
    }
}
