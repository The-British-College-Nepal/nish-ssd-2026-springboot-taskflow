package com.ssd.taskflow.service;

import com.ssd.taskflow.dto.CreateTaskRequest;
import com.ssd.taskflow.dto.TaskResponse;
import com.ssd.taskflow.exception.ProjectNotFoundException;
import com.ssd.taskflow.exception.TaskNotFoundException;
import com.ssd.taskflow.model.Project;
import com.ssd.taskflow.model.Task;
import com.ssd.taskflow.model.TaskStatus;
import com.ssd.taskflow.repository.ProjectRepository;
import com.ssd.taskflow.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business Logic Layer for TaskFlow.
 *
 * Uses Constructor Injection (recommended over @Autowired field injection!).
 *
 * Students will implement these methods step-by-step:
 *  - Step 2: createTask, getAllTasks, getTaskById, updateTask, deleteTask
 *  - Step 3: link Task to Project (projectId), filter by status, getTasksByProject
 *  - Step 6: claimTask (reproduce the race condition, then fix with @Version!)
 */
@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;

    public TaskService(TaskRepository taskRepository, ProjectRepository projectRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional
    public TaskResponse createTask(CreateTaskRequest request) {
        // The Task constructor defaults a null status to TaskStatus.TODO.
        Task task = new Task(request.title(), request.description(), request.status(), request.dueDate());
        task.setProject(findProjectOrNull(request.projectId()));
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getAllTasks(TaskStatus status) {
        List<Task> tasks = (status != null)
                ? taskRepository.findByStatus(status)
                : taskRepository.findAll();
        return tasks.stream().map(TaskResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id) {
        return TaskResponse.from(findTask(id));
    }

    @Transactional
    public TaskResponse updateTask(Long id, CreateTaskRequest request) {
        Task task = findTask(id);
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setDueDate(request.dueDate());
        task.setProject(findProjectOrNull(request.projectId()));
        // Status is a required column, so an omitted status keeps the current value.
        if (request.status() != null) {
            task.setStatus(request.status());
        }
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        taskRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByProject(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ProjectNotFoundException(projectId);
        }
        return taskRepository.findByProjectId(projectId).stream()
                .map(TaskResponse::from)
                .toList();
    }

    @Transactional
    public TaskResponse claimTask(Long taskId, String username) {
        // TODO (Step 6 — RACE CONDITION LAB):
        // 1. Load the task by id (throw TaskNotFoundException if missing).
        // 2. If task.getAssignedTo() != null, throw new TaskAlreadyClaimedException(taskId, task.getAssignedTo()).
        // 3. Set task.setAssignedTo(username) and task.setStatus(TaskStatus.IN_PROGRESS).
        // 4. Save and flush (taskRepository.saveAndFlush(task)) and return TaskResponse.from(saved).
        //
        // EXPERIMENT: Run Step6RaceConditionTest BEFORE adding @Version to Task.java — watch it FAIL!
        // Then add @Version to Task.java and re-run — watch Optimistic Locking save the day!
        throw new UnsupportedOperationException("TODO (Step 6): Implement claimTask()");
    }

    private Task findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    private Project findProjectOrNull(Long projectId) {
        if (projectId == null) {
            return null;
        }
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));
    }
}
