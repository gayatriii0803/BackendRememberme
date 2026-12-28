package com.rememberme.controller;

import com.rememberme.dto.LinkedCaregiverResponse;
import com.rememberme.service.CaregiverLinkService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Patient-only endpoints (enforced by SecurityConfig: hasRole("PATIENT")).
 */
@RestController
@RequestMapping("/api/v1/patient/caregivers")
public class PatientCaregiverController {

    private final CaregiverLinkService caregiverLinkService;

    public PatientCaregiverController(CaregiverLinkService caregiverLinkService) {
        this.caregiverLinkService = caregiverLinkService;
    }

    @GetMapping
    public ResponseEntity<List<LinkedCaregiverResponse>> listCaregivers(Authentication authentication) {
        return ResponseEntity.ok(caregiverLinkService.getLinkedCaregivers(authentication.getName()));
    }
}
