package com.ssd.taskflow.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Step 1: Your First Spring Boot REST Controller!
 *
 * TODO (Step 1):
 *  - Implement GET /api/health to return a JSON map containing:
 *      "status": "UP"
 *      "service": "taskflow"
 *      "javaVersion": System.getProperty("java.version")
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "service", "taskflow",
                "javaVersion", System.getProperty("java.version")
        );
    }
}
