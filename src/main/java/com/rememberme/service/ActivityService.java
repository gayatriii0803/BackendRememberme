package com.rememberme.service;

import com.rememberme.dto.ActivityRequest;
import com.rememberme.dto.ActivityResponse;
import com.rememberme.entity.DailyActivity;
import com.rememberme.entity.Patient;
import com.rememberme.exception.ApiException;
import com.rememberme.repository.DailyActivityRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class ActivityService {

    private final DailyActivityRepository activityRepository;
    private final AccessControlService accessControl;

    public ActivityService(DailyActivityRepository activityRepository, AccessControlService accessControl) {
        this.activityRepository = activityRepository;
        this.accessControl = accessControl;
    }

    @Transactional(readOnly = true)
    public List<ActivityResponse> listForCaregiver(String caregiverUsername, Long patientId) {
        Patient patient = accessControl.requireLinkedPatientForCaregiver(caregiverUsername, patientId);
        return activityRepository.findByPatientIdOrderByScheduledTimeAscIdAsc(patient.getId())
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ActivityResponse> listForPatient(String patientUsername) {
        Patient patient = accessControl.requirePatientByUsername(patientUsername);
        return activityRepository.findByPatientIdOrderByScheduledTimeAscIdAsc(patient.getId())
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public ActivityResponse create(String caregiverUsername, Long patientId, ActivityRequest request) {
        Patient patient = accessControl.requireLinkedPatientForCaregiver(caregiverUsername, patientId);
        DailyActivity activity = new DailyActivity();
        activity.setPatient(patient);
        applyRequest(activity, request);
        return toResponse(activityRepository.save(activity));
    }

    @Transactional
    public ActivityResponse update(String caregiverUsername, Long patientId, Long activityId, ActivityRequest request) {
        Patient patient = accessControl.requireLinkedPatientForCaregiver(caregiverUsername, patientId);
        DailyActivity activity = activityRepository.findByIdAndPatientId(activityId, patient.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Activity not found."));
        applyRequest(activity, request);
        return toResponse(activityRepository.save(activity));
    }

    @Transactional
    public void delete(String caregiverUsername, Long patientId, Long activityId) {
        Patient patient = accessControl.requireLinkedPatientForCaregiver(caregiverUsername, patientId);
        DailyActivity activity = activityRepository.findByIdAndPatientId(activityId, patient.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Activity not found."));
        activityRepository.delete(activity);
    }

    @Transactional
    public ActivityResponse toggleCompletionForPatient(String patientUsername, Long activityId, boolean completed) {
        Patient patient = accessControl.requirePatientByUsername(patientUsername);
        DailyActivity activity = activityRepository.findByIdAndPatientId(activityId, patient.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Activity not found."));
        activity.setCompleted(completed);
        activity.setCompletedAt(completed ? Instant.now() : null);
        return toResponse(activityRepository.save(activity));
    }

    private void applyRequest(DailyActivity activity, ActivityRequest request) {
        activity.setTitle(request.title().trim());
        activity.setScheduledTime(padTime(request.scheduledTime().trim()));
        activity.setIcon(request.icon() != null && !request.icon().isBlank() ? request.icon().trim() : "calendar");
        activity.setNotes(request.notes() != null && !request.notes().isBlank() ? request.notes().trim() : null);
    }

    private String padTime(String time) {
        String[] parts = time.split(":");
        int h = Integer.parseInt(parts[0]);
        int m = Integer.parseInt(parts[1]);
        return String.format("%02d:%02d", h, m);
    }

    private ActivityResponse toResponse(DailyActivity a) {
        return new ActivityResponse(
                a.getId(),
                a.getPatient().getId(),
                a.getTitle(),
                a.getScheduledTime(),
                a.getIcon(),
                a.isCompleted(),
                a.getCompletedAt(),
                a.getNotes()
        );
    }
}
