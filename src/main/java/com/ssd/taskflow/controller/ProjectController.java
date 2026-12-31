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
        Project saved = projectRepository.save(new Project(request.name(), request.description()));
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    @GetMapping("/{id}/tasks")
    public List<TaskResponse> getProjectTasks(@PathVariable Long id) {
        return taskService.getTasksByProject(id);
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
