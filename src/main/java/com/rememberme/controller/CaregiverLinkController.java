package com.rememberme.controller;

import com.rememberme.dto.LinkPatientRequest;
import com.rememberme.dto.LinkedPatientResponse;
import com.rememberme.dto.PatientProfileUpdateRequest;
import com.rememberme.service.CaregiverLinkService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Caregiver-only endpoints (enforced by SecurityConfig: hasRole("CAREGIVER")).
 */
@RestController
@RequestMapping("/api/v1/caregiver/patients")
public class CaregiverLinkController {

    private final CaregiverLinkService caregiverLinkService;

    public CaregiverLinkController(CaregiverLinkService caregiverLinkService) {
        this.caregiverLinkService = caregiverLinkService;
    }

    @GetMapping
    public ResponseEntity<List<LinkedPatientResponse>> listPatients(Authentication authentication) {
        return ResponseEntity.ok(caregiverLinkService.getLinkedPatients(authentication.getName()));
    }

    @PostMapping("/link")
    public ResponseEntity<LinkedPatientResponse> linkPatient(
            Authentication authentication,
            @Valid @RequestBody LinkPatientRequest request
    ) {
        LinkedPatientResponse linked = caregiverLinkService.linkPatient(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(linked);
    }

    @PutMapping("/{patientId}/profile")
    public ResponseEntity<LinkedPatientResponse> updatePatientProfile(
            Authentication authentication,
            @PathVariable Long patientId,
            @Valid @RequestBody PatientProfileUpdateRequest request
    ) {
        return ResponseEntity.ok(
                caregiverLinkService.updatePatientProfile(authentication.getName(), patientId, request)
        );
    }

    @DeleteMapping("/{patientId}")
    public ResponseEntity<Map<String, String>> unlinkPatient(
            Authentication authentication,
            @PathVariable Long patientId
    ) {
        caregiverLinkService.unlinkPatient(authentication.getName(), patientId);
        return ResponseEntity.ok(Map.of("message", "Patient unlinked successfully."));
    }
}
