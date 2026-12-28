package com.rememberme.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Phase 1 health endpoint to verify that:
 * 1. React Native (Axios) can reach Spring Boot
 * 2. Spring Boot can reach MySQL via the configured DataSource
 */
@RestController
@RequestMapping("/api/v1")
public class HealthController {

    private final DataSource dataSource;

    public HealthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("service", "rememberme-backend");
        body.put("timestamp", Instant.now().toString());

        try (Connection connection = dataSource.getConnection()) {
            boolean dbValid = connection.isValid(2);
            body.put("status", dbValid ? "UP" : "DEGRADED");
            body.put("database", dbValid ? "UP" : "DOWN");
            body.put("databaseProduct", connection.getMetaData().getDatabaseProductName());
            body.put("message", dbValid
                    ? "RememberMe backend and MySQL database are connected."
                    : "Backend is running, but MySQL did not respond.");
            return ResponseEntity.status(dbValid ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE).body(body);
        } catch (SQLException ex) {
            body.put("status", "DOWN");
            body.put("database", "DOWN");
            body.put("message", "Backend is running, but failed to connect to MySQL: " + ex.getMessage());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
        }
    }
}
