package com.ssd.taskflow;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class Step5SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Step 5: Public health endpoint remains accessible without credentials")
    void healthIsPublic() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Step 5: Unauthenticated request to /api/tasks returns 401 Unauthorized")
    void unauthenticatedTasksReturns401() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Step 5: USER (alice) can read tasks (200) but cannot create projects (403 Forbidden)")
    void userRoleEnforced() throws Exception {
        mockMvc.perform(get("/api/tasks").with(httpBasic("alice", "password")))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/projects")
                        .with(httpBasic("alice", "password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Unauthorized Project", "description": "Should be 403" }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Step 5: ADMIN (admin) can create projects (201 Created)")
    void adminRoleAllowed() throws Exception {
        mockMvc.perform(post("/api/projects")
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Admin Authorized Project", "description": "Should be 201" }
                                """))
                .andExpect(status().isCreated());
    }
}
