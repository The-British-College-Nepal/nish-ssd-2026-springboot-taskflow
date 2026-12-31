package com.ssd.taskflow;

import com.ssd.taskflow.exception.TaskAlreadyClaimedException;
import com.ssd.taskflow.model.Task;
import com.ssd.taskflow.model.TaskStatus;
import com.ssd.taskflow.repository.TaskRepository;
import com.ssd.taskflow.service.TaskService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class Step6RaceConditionTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TaskService taskService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Step 6: 6 concurrent users racing to claim the same task -> EXACTLY 1 wins, 5 get conflict")
    void concurrentTaskClaimAllowsOnlyOneWinner() throws Exception {
        Task saved = taskRepository.saveAndFlush(
                new Task("Race Condition Bounty Task", "Only one user may claim this!", TaskStatus.TODO, null)
        );
        Long taskId = saved.getId();

        List<String> users = List.of("alice", "bob", "charlie", "dave", "eve", "frank");
        ExecutorService executor = Executors.newFixedThreadPool(users.size());
        CountDownLatch readyLatch = new CountDownLatch(users.size());
        CountDownLatch startGun = new CountDownLatch(1);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);

        List<Future<?>> futures = users.stream().<Future<?>>map(user -> executor.submit(() -> {
            readyLatch.countDown();
            try {
                startGun.await(); // All 6 threads fire at the exact same millisecond!
                taskService.claimTask(taskId, user);
                successCount.incrementAndGet();
            } catch (ObjectOptimisticLockingFailureException | TaskAlreadyClaimedException ex) {
                conflictCount.incrementAndGet();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        })).toList();

        readyLatch.await(5, TimeUnit.SECONDS);
        startGun.countDown();

        for (Future<?> f : futures) {
            f.get(10, TimeUnit.SECONDS);
        }
        executor.shutdown();

        Task finalTask = taskRepository.findById(taskId).orElseThrow();
        assertNotNull(finalTask.getAssignedTo(), "Task must be assigned to the single winning user");
        assertEquals(1, successCount.get(),
                "RACE CONDITION DETECTED! Expected exactly 1 winner, but " + successCount.get()
                        + " users succeeded. Did you add @Version to Task.java?");
        assertEquals(users.size() - 1, conflictCount.get(),
                "All other concurrent claim attempts must fail with Optimistic Locking or Already Claimed conflict");
    }

    @Test
    @DisplayName("Step 6: HTTP POST /api/tasks/{id}/claim returns 200 for first user and 409 Conflict for second")
    void claimEndpointReturns409OnSecondClaim() throws Exception {
        Task saved = taskRepository.saveAndFlush(
                new Task("Claimable API Task", "Test HTTP 409 response", TaskStatus.TODO, null)
        );

        mockMvc.perform(post("/api/tasks/{id}/claim", saved.getId())
                        .with(httpBasic("alice", "password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignedTo").value("alice"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(post("/api/tasks/{id}/claim", saved.getId())
                        .with(httpBasic("bob", "password")))
                .andExpect(status().isConflict());
    }
}
