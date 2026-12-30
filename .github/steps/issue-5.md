## 🎯 Objective: Authentication & Authorization with Spring Security 6
Lock down TaskFlow so **Authentication (401)** and **Role-Based Authorization (403)** are strictly enforced.

### 📋 Requirements
Update `src/main/java/com/ssd/taskflow/config/SecurityConfig.java`:
1. Add `@EnableMethodSecurity` on `SecurityConfig` so `@PreAuthorize("hasRole('ADMIN')")` works.
2. In `SecurityFilterChain`:
   - Disable CSRF (stateless API) and allow same-origin frames (for `/h2-console`).
   - Permit public access to: `/api/health`, `/actuator/health`, `/swagger-ui/**`, `/swagger-ui.html`, `/v3/api-docs/**`, `/h2-console/**`.
   - Require authentication for all other requests (`.anyRequest().authenticated()`).
   - Enable HTTP Basic (`.httpBasic(Customizer.withDefaults())`).
3. Register a `BCryptPasswordEncoder` bean.
4. Register an `InMemoryUserDetailsManager` bean with 3 BCrypt-encoded users:
   - `alice` / `password` → roles: `USER`
   - `bob` / `password` → roles: `USER`
   - `admin` / `admin123` → roles: `ADMIN`, `USER`

### ⚠️ Watch Out for This Classic AI Trap!
AI sometimes generates **Spring Boot 2** syntax (`WebSecurityConfigurerAdapter` or `antMatchers`). Reject it! Spring Security 6 uses `SecurityFilterChain` + `requestMatchers(...)`.

### ✅ Verify Locally in IntelliJ
Run `Step5SecurityTest` (and try `[Step 5]` in `requests.http` to see `401` vs `403` vs `201`), then commit and push to `main`!
