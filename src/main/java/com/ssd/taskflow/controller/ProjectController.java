package com.ssd.taskflow.controller;

import com.ssd.taskflow.dto.CreateProjectRequest;
import com.ssd.taskflow.dto.TaskResponse;
import com.ssd.taskflow.exception.ProjectNotFoundException;
import com.ssd.taskflow.model.Project;
import com.ssd.taskflow.repository.ProjectRepository;
import com.ssd.taskflow.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Step 3 & Step 5: REST Controller for Projects.
 */
@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectRepository projectRepository;
    private final TaskService taskService;

    public ProjectController(ProjectRepository projectRepository, TaskService taskService) {
        this.projectRepository = projectRepository;
        this.taskService = taskService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Project> createProject(@Valid @RequestBody CreateProjectRequest request) {
        // TODO (Step 3): Save a new Project and return HTTP 201 Created
        throw new UnsupportedOperationException("TODO (Step 3): Implement POST /api/projects");
    }

    @GetMapping
    public List<Project> getAllProjects() {
        // TODO (Step 3): Return projectRepository.findAll()
        throw new UnsupportedOperationException("TODO (Step 3): Implement GET /api/projects");
    }

    @GetMapping("/{id}/tasks")
    public List<TaskResponse> getProjectTasks(@PathVariable Long id) {
        // TODO (Step 3): Return taskService.getTasksByProject(id)
        throw new UnsupportedOperationException("TODO (Step 3): Implement GET /api/projects/{id}/tasks");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProject(@PathVariable Long id) {
        // TODO (Step 5): Verify project exists (throw ProjectNotFoundException if not), then deleteById(id)
        if (!projectRepository.existsById(id)) {
            throw new ProjectNotFoundException(id);
        }
        projectRepository.deleteById(id);
    }
}
