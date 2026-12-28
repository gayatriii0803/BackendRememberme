package com.rememberme.service;

import com.rememberme.entity.Caregiver;
import com.rememberme.entity.Patient;
import com.rememberme.entity.User;
import com.rememberme.exception.ApiException;
import com.rememberme.repository.CaregiverPatientRepository;
import com.rememberme.repository.CaregiverRepository;
import com.rememberme.repository.PatientRepository;
import com.rememberme.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * Centralizes authorization checks so caregivers can ONLY access
 * patients explicitly linked to them in `caregiver_patients`, and
 * patients can ONLY access their own profile.
 */
@Service
public class AccessControlService {

    private final UserRepository userRepository;
    private final CaregiverRepository caregiverRepository;
    private final PatientRepository patientRepository;
    private final CaregiverPatientRepository caregiverPatientRepository;

    public AccessControlService(
            UserRepository userRepository,
            CaregiverRepository caregiverRepository,
            PatientRepository patientRepository,
            CaregiverPatientRepository caregiverPatientRepository
    ) {
        this.userRepository = userRepository;
        this.caregiverRepository = caregiverRepository;
        this.patientRepository = patientRepository;
        this.caregiverPatientRepository = caregiverPatientRepository;
    }

    public Patient requireLinkedPatientForCaregiver(String caregiverUsername, Long patientId) {
        User user = userRepository.findByUsernameIgnoreCase(caregiverUsername)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
        Caregiver caregiver = caregiverRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Caregiver profile not found."));
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Patient not found."));

        boolean linked = caregiverPatientRepository.existsByCaregiverIdAndPatientId(caregiver.getId(), patient.getId());
        if (!linked) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You are not linked to this patient.");
        }
        return patient;
    }

    public Patient requirePatientByUsername(String patientUsername) {
        User user = userRepository.findByUsernameIgnoreCase(patientUsername)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
        return patientRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Patient profile not found."));
    }
}
