package com.ssd.taskflow.dto;

import com.ssd.taskflow.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * Step 2 DTO (Java Record): Incoming payload for creating or updating a Task.
 *
 * Notice how clean Java records are for immutable DTOs — no boilerplate getters/setters!
 */
public record CreateTaskRequest(
        @NotBlank(message = "Task title is required")
        @Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters")
        String title,

        @Size(max = 500, message = "Description must be at most 500 characters")
        String description,

        TaskStatus status,

        LocalDate dueDate,

        Long projectId
) {
}
