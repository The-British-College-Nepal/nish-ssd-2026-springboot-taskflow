## 🎯 Objective: Interactive OpenAPI/Swagger Docs, Actuator & Unit Testing
AI can write code fast—your job as an engineer is to **document** and **verify** it.

### 📋 Requirements
1. Start `TaskflowApplication` and explore your live auto-generated API documentation at:
   - **Swagger UI:** `http://localhost:8080/swagger-ui.html`
   - **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`
   - **Actuator Health:** `http://localhost:8080/actuator/health`
2. Use AI to generate a **pure JUnit 5 + Mockito unit test** (`src/test/java/com/ssd/taskflow/TaskServiceUnitTest.java`) testing at least 3 edge cases of `TaskService` (e.g., `getTaskById` throws `TaskNotFoundException`, `createTask` defaults null status to `TODO`, `deleteTask` throws when ID is missing).
3. Verify all tests (including `Step4DocsAndServiceTest`) pass cleanly!

### 🤖 AI Pair-Programming Prompt to Try
> *"Write a JUnit 5 + Mockito unit test class `TaskServiceUnitTest` for `TaskService` using `@ExtendWith(MockitoExtension.class)` without loading the Spring context. Include edge cases for null status and missing task IDs."*

### ✅ Verify Locally in IntelliJ
Run `Step4DocsAndServiceTest` and your new `TaskServiceUnitTest`, then commit and push to `main`!
