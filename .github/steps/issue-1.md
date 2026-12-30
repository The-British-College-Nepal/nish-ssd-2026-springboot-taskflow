## 🎯 Objective: Your First Spring Boot REST Endpoint
Build and verify your first Spring Boot endpoint and understand how Spring Boot auto-configures an embedded Tomcat server and JSON serialization.

### 📋 Requirements
Open `src/main/java/com/ssd/taskflow/controller/HealthController.java` and implement `GET /api/health` so it returns a JSON object with:
```json
{
  "status": "UP",
  "service": "taskflow",
  "javaVersion": "25.0.2"
}
```
*(Hint: use `System.getProperty("java.version")` for `javaVersion`.)*

### 🤖 AI Pair-Programming Prompt to Try
> *"Explain what `@SpringBootApplication` and `@RestController` do in Spring Boot 3.5 with Java 25, and show me how `Map.of(...)` gets serialized to JSON by Jackson."*

### ✅ Verify Locally in IntelliJ
1. Run `Step1HealthApiTest` (right-click class ➡️ **Run**).
2. Run `TaskflowApplication` and click ▶ on `[Step 1]` inside `requests.http`.
3. Commit and push to `main` (or open a PR and merge into `main`) to unlock **Task 2**!
