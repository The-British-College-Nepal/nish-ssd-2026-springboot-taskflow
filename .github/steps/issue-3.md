## 🎯 Objective: Spring Data JPA, Relationships (`@ManyToOne`) & H2 Database
Connect **Projects** and **Tasks** in a relational database using Spring Data JPA without writing raw SQL.

### 📋 Requirements
1. **`ProjectController.java`:**
   - `POST /api/projects` — save a new `Project` and return `201 Created`.
   - `GET /api/projects` — return all projects.
   - `GET /api/projects/{id}/tasks` — delegate to `taskService.getTasksByProject(id)`.
2. **`TaskService.java`:**
   - In `createTask(request)`: if `request.projectId() != null`, look up the `Project` via `projectRepository` (throw `ProjectNotFoundException` if missing) and attach it via `task.setProject(project)`.
   - In `getTasksByProject(projectId)`: verify the project exists, then return `taskRepository.findByProjectId(projectId)` mapped to `TaskResponse`.
   - In `getAllTasks(status)`: when `status != null`, call `taskRepository.findByStatus(status)`.

### 🔍 Inspect the Database Live
Run `TaskflowApplication` and open **http://localhost:8080/h2-console**
* JDBC URL: `jdbc:h2:mem:taskflowdb` | User: `sa` | Password: *(empty)*

### 🤖 AI Pair-Programming Prompt to Try
> *"Explain why `Task.project` uses `@ManyToOne(fetch = FetchType.LAZY)` and why returning `TaskResponse` DTOs prevents `LazyInitializationException` and JSON infinite recursion."*

### ✅ Verify Locally in IntelliJ
Run `Step3JpaRelationTest`, commit, and push to `main`!
