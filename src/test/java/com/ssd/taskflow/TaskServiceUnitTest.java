package com.ssd.taskflow;

import com.ssd.taskflow.dto.CreateTaskRequest;
import com.ssd.taskflow.dto.TaskResponse;
import com.ssd.taskflow.exception.ProjectNotFoundException;
import com.ssd.taskflow.exception.TaskNotFoundException;
import com.ssd.taskflow.model.Task;
import com.ssd.taskflow.model.TaskStatus;
import com.ssd.taskflow.repository.ProjectRepository;
import com.ssd.taskflow.repository.TaskRepository;
import com.ssd.taskflow.service.TaskService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Step 4: Pure unit tests. No Spring context or database, so repositories are mocked.
 */
@ExtendWith(MockitoExtension.class)
class TaskServiceUnitTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    @DisplayName("getTaskById throws TaskNotFoundException when the ID is missing")
    void getTaskByIdThrowsWhenMissing() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> taskService.getTaskById(99L));
    }

    @Test
    @DisplayName("createTask defaults a null status to TODO")
    void createTaskDefaultsNullStatusToTodo() {
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        TaskResponse response = taskService.createTask(
                new CreateTaskRequest("Write tests", null, null, null, null));

        assertEquals(TaskStatus.TODO, response.status());
    }

    @Test
    @DisplayName("createTask throws and saves nothing when the project is missing")
    void createTaskThrowsWhenProjectMissing() {
        when(projectRepository.findById(42L)).thenReturn(Optional.empty());

        assertThrows(ProjectNotFoundException.class, () -> taskService.createTask(
                new CreateTaskRequest("Write tests", null, null, null, 42L)));
        verify(taskRepository, never()).save(any());
    }

    @Test
    @DisplayName("updateTask keeps the current status when the request omits it")
    void updateTaskKeepsStatusWhenNull() {
        Task existing = new Task("Old title", null, TaskStatus.IN_PROGRESS, null);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(taskRepository.save(existing)).thenReturn(existing);

        TaskResponse response = taskService.updateTask(1L,
                new CreateTaskRequest("New title", null, null, null, null));

        assertEquals("New title", response.title());
        assertEquals(TaskStatus.IN_PROGRESS, response.status());
    }

    @Test
    @DisplayName("deleteTask throws and deletes nothing when the ID is missing")
    void deleteTaskThrowsWhenMissing() {
        when(taskRepository.existsById(99L)).thenReturn(false);

        assertThrows(TaskNotFoundException.class, () -> taskService.deleteTask(99L));
        verify(taskRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("getAllTasks filters in the repository when a status is given")
    void getAllTasksFiltersByStatus() {
        when(taskRepository.findByStatus(TaskStatus.DONE))
                .thenReturn(List.of(new Task("Finished", null, TaskStatus.DONE, null)));

        List<TaskResponse> tasks = taskService.getAllTasks(TaskStatus.DONE);

        assertEquals(1, tasks.size());
        verify(taskRepository, never()).findAll();
    }
}
