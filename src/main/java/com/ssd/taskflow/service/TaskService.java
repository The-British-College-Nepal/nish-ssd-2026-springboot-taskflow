package com.ssd.taskflow.service;

import com.ssd.taskflow.dto.CreateTaskRequest;
import com.ssd.taskflow.dto.TaskResponse;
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
        // TODO (Step 2 & Step 3):
        // 1. Create a new Task from request (default status to TaskStatus.TODO if null)
        // 2. If request.projectId() != null, look up Project via projectRepository (throw ProjectNotFoundException if missing)
        // 3. Save via taskRepository and return TaskResponse.from(saved)
        throw new UnsupportedOperationException("TODO (Step 2): Implement createTask()");
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getAllTasks(TaskStatus status) {
        // TODO (Step 2 & Step 3):
        // If status != null, return taskRepository.findByStatus(status);
        // otherwise return taskRepository.findAll();
        // Map each Task to TaskResponse.from(task).
        throw new UnsupportedOperationException("TODO (Step 2): Implement getAllTasks()");
    }

    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id) {
        // TODO (Step 2):
        // Find by id or throw new TaskNotFoundException(id).
        throw new UnsupportedOperationException("TODO (Step 2): Implement getTaskById()");
    }

    @Transactional
    public TaskResponse updateTask(Long id, CreateTaskRequest request) {
        // TODO (Step 2):
        // Find existing task (or throw TaskNotFoundException), update fields, save, and return TaskResponse.
        throw new UnsupportedOperationException("TODO (Step 2): Implement updateTask()");
    }

    @Transactional
    public void deleteTask(Long id) {
        // TODO (Step 2):
        // Verify task exists (or throw TaskNotFoundException), then deleteById(id).
        throw new UnsupportedOperationException("TODO (Step 2): Implement deleteTask()");
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByProject(Long projectId) {
        // TODO (Step 3):
        // Verify project exists (or throw ProjectNotFoundException), then return taskRepository.findByProjectId(projectId).
        throw new UnsupportedOperationException("TODO (Step 3): Implement getTasksByProject()");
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
}
