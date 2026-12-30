package com.ssd.taskflow.controller;

import com.ssd.taskflow.dto.CreateTaskRequest;
import com.ssd.taskflow.dto.TaskResponse;
import com.ssd.taskflow.model.TaskStatus;
import com.ssd.taskflow.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Step 2, 3, 5 & 6: REST Controller for Tasks.
 *
 * Notice: Controllers stay THIN! They only handle HTTP mapping, validation (@Valid),
 * status codes, and delegate all business logic to TaskService.
 */
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody CreateTaskRequest request) {
        // TODO (Step 2): Call taskService.createTask(request) and return HTTP 201 Created
        throw new UnsupportedOperationException("TODO (Step 2): Implement POST /api/tasks");
    }

    @GetMapping
    public List<TaskResponse> getAllTasks(@RequestParam(required = false) TaskStatus status) {
        // TODO (Step 2 & 3): Return taskService.getAllTasks(status)
        throw new UnsupportedOperationException("TODO (Step 2): Implement GET /api/tasks");
    }

    @GetMapping("/{id}")
    public TaskResponse getTaskById(@PathVariable Long id) {
        // TODO (Step 2): Return taskService.getTaskById(id)
        throw new UnsupportedOperationException("TODO (Step 2): Implement GET /api/tasks/{id}");
    }

    @PutMapping("/{id}")
    public TaskResponse updateTask(@PathVariable Long id, @Valid @RequestBody CreateTaskRequest request) {
        // TODO (Step 2): Return taskService.updateTask(id, request)
        throw new UnsupportedOperationException("TODO (Step 2): Implement PUT /api/tasks/{id}");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@PathVariable Long id) {
        // TODO (Step 2 & Step 5): Call taskService.deleteTask(id)
        // Note: In Step 5, @PreAuthorize("hasRole('ADMIN')") ensures only ADMIN can delete tasks!
        throw new UnsupportedOperationException("TODO (Step 2): Implement DELETE /api/tasks/{id}");
    }

    @PostMapping("/{id}/claim")
    public TaskResponse claimTask(@PathVariable Long id, Authentication authentication) {
        // TODO (Step 6):
        // Extract username: String username = (authentication != null) ? authentication.getName() : "anonymous";
        // Return taskService.claimTask(id, username);
        throw new UnsupportedOperationException("TODO (Step 6): Implement POST /api/tasks/{id}/claim");
    }
}
