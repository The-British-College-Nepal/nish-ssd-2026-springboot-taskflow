package com.ssd.taskflow.repository;

import com.ssd.taskflow.model.Task;
import com.ssd.taskflow.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Step 3: Derived Query Methods.
 * Spring Data JPA parses the method name into SQL automatically!
 *
 * TODO (Step 3):
 *  - Add findByStatus(TaskStatus status)
 *  - Add findByProjectId(Long projectId)
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByStatus(TaskStatus status);

    List<Task> findByProjectId(Long projectId);
}
