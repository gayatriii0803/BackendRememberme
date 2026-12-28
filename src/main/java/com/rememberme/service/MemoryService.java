package com.rememberme.service;

import com.rememberme.dto.MemoryRequest;
import com.rememberme.dto.MemoryResponse;
import com.rememberme.entity.MemoryCategory;
import com.rememberme.entity.Patient;
import com.rememberme.entity.PatientMemory;
import com.rememberme.exception.ApiException;
import com.rememberme.repository.PatientMemoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class MemoryService {

    private final PatientMemoryRepository memoryRepository;
    private final AccessControlService accessControl;
    private final PhotoStorageService photoStorage;

    public MemoryService(
            PatientMemoryRepository memoryRepository,
            AccessControlService accessControl,
            PhotoStorageService photoStorage
    ) {
        this.memoryRepository = memoryRepository;
        this.accessControl = accessControl;
        this.photoStorage = photoStorage;
    }

    @Transactional(readOnly = true)
    public List<MemoryResponse> listForCaregiver(String caregiverUsername, Long patientId, MemoryCategory category) {
        Patient patient = accessControl.requireLinkedPatientForCaregiver(caregiverUsername, patientId);
        return listByPatient(patient.getId(), category);
    }

    @Transactional(readOnly = true)
    public List<MemoryResponse> listForPatient(String patientUsername, MemoryCategory category) {
        Patient patient = accessControl.requirePatientByUsername(patientUsername);
        return listByPatient(patient.getId(), category);
    }

    @Transactional
    public MemoryResponse create(String caregiverUsername, Long patientId, MemoryRequest request) {
        Patient patient = accessControl.requireLinkedPatientForCaregiver(caregiverUsername, patientId);
        PatientMemory memory = new PatientMemory();
        memory.setPatient(patient);
        applyRequest(memory, request);
        return toResponse(memoryRepository.save(memory));
    }

    @Transactional
    public MemoryResponse update(String caregiverUsername, Long patientId, Long memoryId, MemoryRequest request) {
        Patient patient = accessControl.requireLinkedPatientForCaregiver(caregiverUsername, patientId);
        PatientMemory memory = memoryRepository.findByIdAndPatientId(memoryId, patient.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Memory not found."));
        applyRequest(memory, request);
        return toResponse(memoryRepository.save(memory));
    }

    @Transactional
    public MemoryResponse uploadPhoto(String caregiverUsername, Long patientId, Long memoryId, MultipartFile file) {
        Patient patient = accessControl.requireLinkedPatientForCaregiver(caregiverUsername, patientId);
        PatientMemory memory = memoryRepository.findByIdAndPatientId(memoryId, patient.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Memory not found."));

        String oldPhotoUrl = memory.getPhotoUrl();
        String newPhotoUrl = photoStorage.saveMemoryPhoto(file);
        memory.setPhotoUrl(newPhotoUrl);
        MemoryResponse saved = toResponse(memoryRepository.save(memory));
        photoStorage.deleteIfExists(oldPhotoUrl);
        return saved;
    }

    @Transactional
    public void delete(String caregiverUsername, Long patientId, Long memoryId) {
        Patient patient = accessControl.requireLinkedPatientForCaregiver(caregiverUsername, patientId);
        PatientMemory memory = memoryRepository.findByIdAndPatientId(memoryId, patient.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Memory not found."));
        String oldPhotoUrl = memory.getPhotoUrl();
        memoryRepository.delete(memory);
        photoStorage.deleteIfExists(oldPhotoUrl);
    }

    private List<MemoryResponse> listByPatient(Long patientId, MemoryCategory category) {
        List<PatientMemory> list = category != null
                ? memoryRepository.findByPatientIdAndCategoryOrderByCreatedAtDesc(patientId, category)
                : memoryRepository.findByPatientIdOrderByCreatedAtDesc(patientId);
        return list.stream().map(this::toResponse).toList();
    }

    private void applyRequest(PatientMemory memory, MemoryRequest request) {
        memory.setCategory(request.category());
        memory.setTitle(request.title().trim());
        memory.setSubtitle(blankToNull(request.subtitle()));
        memory.setStory(blankToNull(request.story()));
        String defaultEmoji = switch (request.category()) {
            case FAMILY -> "👨‍👩‍👧";
            case PLACES -> "🏡";
            case STORIES -> "📖";
        };
        memory.setEmoji(request.emoji() != null && !request.emoji().isBlank() ? request.emoji().trim() : defaultEmoji);
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private MemoryResponse toResponse(PatientMemory m) {
        return new MemoryResponse(
                m.getId(),
                m.getPatient().getId(),
                m.getCategory(),
                m.getTitle(),
                m.getSubtitle(),
                m.getStory(),
                m.getEmoji(),
                m.getPhotoUrl(),
                m.getCreatedAt(),
                m.getUpdatedAt()
        );
    }
}
