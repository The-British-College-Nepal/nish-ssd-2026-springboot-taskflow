## 🎯 Objective: Reproduce & Fix a Real Concurrency Race Condition (`@Version`)
Two users (`alice` and `bob`) click **"Claim Task"** at the exact same millisecond. Without concurrency control, both succeed and one silently overwrites the other (**Lost Update**)!

### 📋 Part 1: Reproduce the Bug First!
1. Implement `TaskService.claimTask(Long taskId, String username)`:
   - Load task by ID (throw `TaskNotFoundException` if missing).
   - If `task.getAssignedTo() != null`, throw `new TaskAlreadyClaimedException(taskId, task.getAssignedTo())`.
   - Set `task.setAssignedTo(username)` and `task.setStatus(TaskStatus.IN_PROGRESS)`.
   - Save with `taskRepository.saveAndFlush(task)` and return `TaskResponse.from(saved)`.
2. Implement `POST /api/tasks/{id}/claim` in `TaskController.java`.
3. **Run `Step6RaceConditionTest` BEFORE editing `Task.java`** — watch 6 concurrent threads collide and **FAIL** the test!

### 📋 Part 2: Fix It with JPA Optimistic Locking (`@Version`)
1. Open `src/main/java/com/ssd/taskflow/model/Task.java`.
2. Add:
   ```java
   @Version
   private Long version;
   ```
3. Re-run `Step6RaceConditionTest`! Hibernate now appends `WHERE id = ? AND version = ?` — **exactly 1 thread wins**, and the other 5 fail cleanly with `ObjectOptimisticLockingFailureException` (mapped to HTTP **`409 Conflict`** in `GlobalExceptionHandler`).

### 🤖 AI Pair-Programming Prompt to Try
> *"Explain how JPA `@Version` Optimistic Locking prevents the Lost Update race condition in `claimTask()`, and compare it to `@Lock(LockModeType.PESSIMISTIC_WRITE)`."*

### ✅ Verify Locally in IntelliJ
Run **all 6 test classes** (`Step1` → `Step6`), commit, and push to `main` to complete the bootcamp! 🏆
