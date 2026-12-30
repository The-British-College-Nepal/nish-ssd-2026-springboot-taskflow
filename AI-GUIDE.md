# 🤖 AI-Assisted Spring Boot Playbook

In this course, **you are encouraged to use AI** (GitHub Copilot, Gemini, ChatGPT, Claude) as a **pair programmer** — not an autopilot.

---

## 🧭 The 4-Step Engineering Rule
> **Prompt ➡️ Read ➡️ Verify ➡️ Explain**

1. **Prompt with constraints:** Always specify your exact stack so AI doesn't generate outdated code.
2. **Read every line:** Never blindly paste. Check imports, annotations, and HTTP status codes.
3. **Verify with tests & debugger:** Run the step's JUnit test in IntelliJ and step through with a breakpoint.
4. **Explain it:** If you can't explain what an annotation does in one sentence, ask AI to explain it *before* committing.

---

## 📋 Copy-Paste Context Prompt (Start Every AI Chat With This)
```text
I am building a Java 25 (LTS) + Spring Boot 3.5 REST API (TaskFlow) using Maven,
Spring Web, Spring Data JPA (H2), Bean Validation, Spring Security 6, and JUnit 5.
Rules:
- Use constructor injection (NEVER @Autowired field injection).
- Use Java records for DTOs (never expose @Entity classes in controllers).
- Use jakarta.* imports (NEVER javax.*).
- Use Spring Security 6 SecurityFilterChain + requestMatchers() (NEVER WebSecurityConfigurerAdapter).
- Keep explanations concise and explain WHY before giving code.
```

---

## 🚨 Top 5 Spring Boot AI Traps (Catch These!)

| AI Trap | What AI Might Generate | What You Should Use Instead |
| :--- | :--- | :--- |
| **1. Legacy Imports** | `import javax.persistence.Entity;` | `import jakarta.persistence.Entity;` |
| **2. Legacy Security** | `extends WebSecurityConfigurerAdapter` / `antMatchers(...)` | `@Bean SecurityFilterChain` + `requestMatchers(...)` |
| **3. Field Injection** | `@Autowired private TaskRepository repo;` | Constructor injection (`private final TaskRepository repo;`) |
| **4. Entity Leakage** | Returning `Task` entity directly from `@RestController` | Return `TaskResponse` Java `record` DTO |
| **5. Missing Concurrency Control** | Naive `findById()` → `if (null)` → `save()` in `claimTask()` | Add `@Version` on `Task` + map `ObjectOptimisticLockingFailureException` → `409 Conflict` |

---

## 🐛 How to Debug Errors With AI Properly
Don't paste *"it doesn't work."* Paste:
1. The **exact exception** + top 5 lines of the stack trace (look for `Caused by:`),
2. The **relevant method**, and
3. **What you expected** vs. what happened.
