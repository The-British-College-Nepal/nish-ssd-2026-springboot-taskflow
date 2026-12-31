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
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createTask(request));
    }

    @GetMapping
    public List<TaskResponse> getAllTasks(@RequestParam(required = false) TaskStatus status) {
        return taskService.getAllTasks(status);
    }

    @GetMapping("/{id}")
    public TaskResponse getTaskById(@PathVariable Long id) {
        return taskService.getTaskById(id);
    }

    @PutMapping("/{id}")
    public TaskResponse updateTask(@PathVariable Long id, @Valid @RequestBody CreateTaskRequest request) {
        return taskService.updateTask(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
    }

    @PostMapping("/{id}/claim")
    public TaskResponse claimTask(@PathVariable Long id, Authentication authentication) {
        // TODO (Step 6):
        // Extract username: String username = (authentication != null) ? authentication.getName() : "anonymous";
        // Return taskService.claimTask(id, username);
        throw new UnsupportedOperationException("TODO (Step 6): Implement POST /api/tasks/{id}/claim");
    }
}
