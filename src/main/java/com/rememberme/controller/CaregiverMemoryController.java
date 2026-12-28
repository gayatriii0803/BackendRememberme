package com.rememberme.controller;

import com.rememberme.dto.MemoryRequest;
import com.rememberme.dto.MemoryResponse;
import com.rememberme.entity.MemoryCategory;
import com.rememberme.service.MemoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/caregiver/patients/{patientId}/memories")
public class CaregiverMemoryController {

    private final MemoryService memoryService;

    public CaregiverMemoryController(MemoryService memoryService) {
        this.memoryService = memoryService;
    }

    @GetMapping
    public ResponseEntity<List<MemoryResponse>> list(
            Authentication authentication,
            @PathVariable Long patientId,
            @RequestParam(required = false) MemoryCategory category
    ) {
        return ResponseEntity.ok(memoryService.listForCaregiver(authentication.getName(), patientId, category));
    }

    @PostMapping
    public ResponseEntity<MemoryResponse> create(
            Authentication authentication,
            @PathVariable Long patientId,
            @Valid @RequestBody MemoryRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(memoryService.create(authentication.getName(), patientId, request));
    }

    @PutMapping("/{memoryId}")
    public ResponseEntity<MemoryResponse> update(
            Authentication authentication,
            @PathVariable Long patientId,
            @PathVariable Long memoryId,
            @Valid @RequestBody MemoryRequest request
    ) {
        return ResponseEntity.ok(memoryService.update(authentication.getName(), patientId, memoryId, request));
    }

    @PostMapping(value = "/{memoryId}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MemoryResponse> uploadPhoto(
            Authentication authentication,
            @PathVariable Long patientId,
            @PathVariable Long memoryId,
            @RequestPart("file") MultipartFile file
    ) {
        return ResponseEntity.ok(memoryService.uploadPhoto(authentication.getName(), patientId, memoryId, file));
    }

    @DeleteMapping("/{memoryId}")
    public ResponseEntity<Map<String, String>> delete(
            Authentication authentication,
            @PathVariable Long patientId,
            @PathVariable Long memoryId
    ) {
        memoryService.delete(authentication.getName(), patientId, memoryId);
        return ResponseEntity.ok(Map.of("message", "Memory deleted."));
    }
}
