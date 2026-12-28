package com.rememberme.controller;

import com.rememberme.dto.ActivityRequest;
import com.rememberme.dto.ActivityResponse;
import com.rememberme.service.ActivityService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/caregiver/patients/{patientId}/activities")
public class CaregiverActivityController {

    private final ActivityService activityService;

    public CaregiverActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping
    public ResponseEntity<List<ActivityResponse>> list(
            Authentication authentication,
            @PathVariable Long patientId
    ) {
        return ResponseEntity.ok(activityService.listForCaregiver(authentication.getName(), patientId));
    }

    @PostMapping
    public ResponseEntity<ActivityResponse> create(
            Authentication authentication,
            @PathVariable Long patientId,
            @Valid @RequestBody ActivityRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(activityService.create(authentication.getName(), patientId, request));
    }

    @PutMapping("/{activityId}")
    public ResponseEntity<ActivityResponse> update(
            Authentication authentication,
            @PathVariable Long patientId,
            @PathVariable Long activityId,
            @Valid @RequestBody ActivityRequest request
    ) {
        return ResponseEntity.ok(activityService.update(authentication.getName(), patientId, activityId, request));
    }

    @DeleteMapping("/{activityId}")
    public ResponseEntity<Map<String, String>> delete(
            Authentication authentication,
            @PathVariable Long patientId,
            @PathVariable Long activityId
    ) {
        activityService.delete(authentication.getName(), patientId, activityId);
        return ResponseEntity.ok(Map.of("message", "Activity deleted."));
    }
}
