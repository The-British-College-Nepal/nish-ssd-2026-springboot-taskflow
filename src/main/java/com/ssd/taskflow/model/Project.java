package com.ssd.taskflow.model;

import jakarta.persistence.*;

/**
 * Step 3 Entity: Represents a Project that owns multiple Tasks.
 *
 * TODO (Step 3):
 *  - Verify @Entity, @Id, @GeneratedValue are configured properly.
 *  - Optionally add a @OneToMany(mappedBy = "project") list if you want bidirectional navigation
 *    (watch out for JSON infinite recursion — always return DTOs, not Entities!).
 */
@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    public Project() {
    }

    public Project(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
