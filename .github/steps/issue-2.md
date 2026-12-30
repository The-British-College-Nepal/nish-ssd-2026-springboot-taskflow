## 🎯 Objective: Layered CRUD Architecture, Java Records & Validation
Implement the full CRUD lifecycle for **Tasks** using the clean 3-layer architecture:
`TaskController` ➡️ `TaskService` ➡️ `TaskRepository`

### 📋 Requirements
1. **`TaskService.java`:** Implement:
   - `createTask(CreateTaskRequest request)` — defaults `status` to `TaskStatus.TODO` if null; saves via `taskRepository`; returns `TaskResponse.from(saved)`.
   - `getAllTasks(TaskStatus status)` — returns all tasks (or filtered by status if non-null).
   - `getTaskById(Long id)` — returns task or throws `TaskNotFoundException(id)`.
   - `updateTask(Long id, CreateTaskRequest request)` — updates fields and saves.
   - `deleteTask(Long id)` — checks existence (throws `TaskNotFoundException` if missing) and deletes.
2. **`TaskController.java`:** Implement `POST /api/tasks` (return `201 Created`), `GET /api/tasks`, `GET /api/tasks/{id}`, `PUT /api/tasks/{id}`, and `DELETE /api/tasks/{id}` (`204 No Content`).
3. **Validation & Errors:** Verify `CreateTaskRequest` (`@NotBlank`, `@Size`) triggers HTTP `400 Bad Request` via `GlobalExceptionHandler`, and missing IDs return `404 Not Found`.

### 🤖 AI Pair-Programming Prompt to Try
> *"Help me implement CRUD methods in `TaskService` and `TaskController` using Java 25 records (`CreateTaskRequest`, `TaskResponse`), constructor injection, and `@Valid`. Do NOT use field injection (`@Autowired`)."*

### ✅ Verify Locally in IntelliJ
Run `Step2TaskCrudTest` and test the `[Step 2]` requests in `requests.http`, then commit and push to `main`!
