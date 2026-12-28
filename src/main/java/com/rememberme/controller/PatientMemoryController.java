package com.rememberme.controller;

import com.rememberme.dto.MemoryResponse;
import com.rememberme.entity.MemoryCategory;
import com.rememberme.service.MemoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/patient/memories")
public class PatientMemoryController {

    private final MemoryService memoryService;

    public PatientMemoryController(MemoryService memoryService) {
        this.memoryService = memoryService;
    }

    @GetMapping
    public ResponseEntity<List<MemoryResponse>> list(
            Authentication authentication,
            @RequestParam(required = false) MemoryCategory category
    ) {
        return ResponseEntity.ok(memoryService.listForPatient(authentication.getName(), category));
    }
}
