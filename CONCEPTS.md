# 📘 Spring Boot Concept Guide (Java 25 LTS)
> **No slides needed.** Read this guide directly on GitHub—all animated diagrams below run natively in your browser.  
> 🌐 Want interactive simulations? Open **[docs/index.html](docs/index.html)** locally (or enable **GitHub Pages** from `/docs` in Repository Settings).

---

## 1. Why Spring Boot? (IoC, DI & Auto-Configuration)
In plain Java, *you* manually `new` every object, wire dependencies, configure an HTTP server, and parse JSON.  
Spring Boot flips this around using **Inversion of Control (IoC)**:

* **Spring Container (ApplicationContext):** Scans your `@RestController`, `@Service`, and `@Repository` classes and manages their lifecycle as **Beans**.
* **Dependency Injection (DI):** Instead of writing `new TaskService(...)`, you declare dependencies in the constructor, and Spring injects them automatically.
* **Auto-Configuration (`@SpringBootApplication`):** Sees `spring-boot-starter-web` and `h2` in `pom.xml`, then automatically configures Tomcat (port 8080), Jackson JSON, and your H2 DataSource.

![Spring Boot Request Lifecycle](docs/assets/request-lifecycle.svg)

> [!TIP]
> **Always use Constructor Injection (`private final`)** rather than `@Autowired` on fields. It makes dependencies immutable and effortless to unit-test with Mockito.

---

## 2. Layered Architecture & Java 25 `record` DTOs
Every production Spring Boot API separates concerns into **3 clean layers**:

| Layer | Annotation | Responsibility | What It Must NEVER Do |
| :--- | :--- | :--- | :--- |
| **Controller** | `@RestController` | HTTP routing, `@Valid`, status codes (`201`, `204`) | Contain business logic or talk to `Repository` directly |
| **Service** | `@Service` | Business rules, `@Transactional` boundaries | Parse raw HTTP headers or return `ResponseEntity` |
| **Repository** | `JpaRepository` | Database queries & persistence | Validate user input or enforce HTTP rules |

### Why DTOs (`record`) Instead of Returning `@Entity`?
Java `record`s give you immutable, 5-line DTOs:
```java
public record CreateTaskRequest(
    @NotBlank @Size(min = 3, max = 100) String title,
    String description,
    TaskStatus status,
    LocalDate dueDate,
    Long projectId
) {}
```
* **Security:** Prevents clients from overwriting sensitive fields (like `id`, `assignedTo`, or `version`).
* **Stability:** Prevents Hibernate `LazyInitializationException` and JSON infinite recursion on relationships.

### Centralized Error Handling (`@RestControllerAdvice`)
Instead of `try/catch` in every controller, throw domain exceptions (`TaskNotFoundException`) and let `GlobalExceptionHandler` translate them cleanly:
* Validation failure (`@Valid`) ➡️ **`400 Bad Request`**
* Missing resource ➡️ **`404 Not Found`**
* Concurrency / already claimed ➡️ **`409 Conflict`**

---

## 3. Persistence with Spring Data JPA & H2
**JPA (Jakarta Persistence API)** maps Java classes (`@Entity`) to SQL tables (`tasks`, `projects`), and **Spring Data JPA** generates SQL queries straight from method names:

```java
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByStatus(TaskStatus status);       // SELECT * FROM tasks WHERE status = ?
    List<Task> findByProjectId(Long projectId);       // SELECT * FROM tasks WHERE project_id = ?
}
```

### TaskFlow Entity Relationship
```mermaid
erDiagram
    PROJECT ||--o{ TASK : contains
    PROJECT {
        Long id PK
        String name
        String description
    }
    TASK {
        Long id PK
        String title
        String description
        TaskStatus status
        LocalDate dueDate
        String assignedTo
        Long project_id FK
        Long version "Added in Step 6 (@Version)"
    }
```

> [!NOTE]
> In class we use **H2** (in-memory SQL database) so you can inspect live tables at `http://localhost:8080/h2-console`. Moving to **PostgreSQL** in production only requires swapping the driver and activating `application-prod.yml`!

---

## 4. Testing, OpenAPI (Swagger) & Actuator
When using AI to generate code, **automated verification is your safety net**:
* **Unit Tests (`JUnit 5` + `Mockito`):** Fast, isolated tests of `TaskService` without starting Tomcat or a database.
* **Integration / MockMvc Tests (`@SpringBootTest` + `MockMvc`):** Tests the full HTTP + Security + JPA pipeline.
* **OpenAPI / Swagger (`springdoc-openapi`):** Auto-generates interactive API docs at `/swagger-ui.html`.
* **Actuator (`/actuator/health`):** Production health checks used by Docker, Kubernetes, and cloud load balancers.

---

## 5. Authentication & Authorization (Spring Security 6)
Never confuse the two:
* **Authentication (AuthN) — *"Who are you?"*** ➡️ Fails with **`401 Unauthorized`**.
* **Authorization (AuthZ) — *"Are you allowed to do this?"*** ➡️ Fails with **`403 Forbidden`**.

![Spring Security 6 Flow](docs/assets/security-flow.svg)

### Modern Spring Security 6 Pattern
```java
@Configuration
@EnableMethodSecurity // Enables @PreAuthorize("hasRole('ADMIN')")
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/health", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults())
            .build();
    }
}
```
* Passwords are **always** hashed with `BCryptPasswordEncoder` — never stored in plain text.

---

## 6. Concurrency & The Race Condition (`@Version`)
What happens when `alice` and `bob` click **"Claim Task #1"** (`POST /api/tasks/1/claim`) at the **exact same millisecond**?

1. **Without locking (Buggy):** Both threads read `assignedTo == null`, both pass the `if` check, and both save. **`bob` silently overwrites `alice`** — a classic **Lost Update** race condition!
2. **With JPA Optimistic Locking (`@Version`):**
   ```java
   @Version
   private Long version;
   ```
   Hibernate automatically rewrites every `UPDATE` into:
   ```sql
   UPDATE tasks SET assigned_to = ?, version = 1 WHERE id = 1 AND version = 0;
   ```
   * **Thread A (`alice`)** commits first → `version` becomes `1` (`1 row updated` → **`200 OK`**).
   * **Thread B (`bob`)** tries `WHERE version = 0` → `0 rows updated` → Hibernate throws `ObjectOptimisticLockingFailureException` → `GlobalExceptionHandler` returns **`409 Conflict`**!

![Race Condition vs Optimistic Locking](docs/assets/race-condition.svg)

### Optimistic vs. Pessimistic Locking
| Strategy | Annotation | How It Works | Best For |
| :--- | :--- | :--- | :--- |
| **Optimistic** *(used in Step 6)* | `@Version` on Entity | Checks version on `UPDATE`; no DB locks held during read | High read, low/medium write contention (REST APIs) |
| **Pessimistic** | `@Lock(PESSIMISTIC_WRITE)` | Runs `SELECT ... FOR UPDATE`; blocks other transactions | Extreme contention (e.g., bank balance, seat inventory) |
