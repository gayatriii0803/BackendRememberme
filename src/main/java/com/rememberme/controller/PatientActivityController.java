package com.rememberme.controller;

import com.rememberme.dto.ActivityResponse;
import com.rememberme.dto.ToggleActivityRequest;
import com.rememberme.service.ActivityService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/patient/activities")
public class PatientActivityController {

    private final ActivityService activityService;

    public PatientActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping
    public ResponseEntity<List<ActivityResponse>> list(Authentication authentication) {
        return ResponseEntity.ok(activityService.listForPatient(authentication.getName()));
    }

    @PatchMapping("/{activityId}/complete")
    public ResponseEntity<ActivityResponse> toggleComplete(
            Authentication authentication,
            @PathVariable Long activityId,
            @RequestBody ToggleActivityRequest request
    ) {
        return ResponseEntity.ok(
                activityService.toggleCompletionForPatient(authentication.getName(), activityId, request.completed())
        );
    }
}
