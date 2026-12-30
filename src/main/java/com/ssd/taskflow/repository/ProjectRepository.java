package com.ssd.taskflow.repository;

import com.ssd.taskflow.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Step 3: Spring Data JPA automatically generates the SQL implementation at runtime!
 */
public interface ProjectRepository extends JpaRepository<Project, Long> {
}
