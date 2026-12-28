package com.rememberme.service;

import com.rememberme.dto.LinkPatientRequest;
import com.rememberme.dto.LinkedCaregiverResponse;
import com.rememberme.dto.LinkedPatientResponse;
import com.rememberme.dto.PatientProfileUpdateRequest;
import com.rememberme.entity.Caregiver;
import com.rememberme.entity.CaregiverPatient;
import com.rememberme.entity.Patient;
import com.rememberme.entity.User;
import com.rememberme.exception.ApiException;
import com.rememberme.repository.CaregiverPatientRepository;
import com.rememberme.repository.CaregiverRepository;
import com.rememberme.repository.PatientRepository;
import com.rememberme.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Manages the many-to-many relationship between caregivers and patients.
 */
@Service
public class CaregiverLinkService {

    private final UserRepository userRepository;
    private final CaregiverRepository caregiverRepository;
    private final PatientRepository patientRepository;
    private final CaregiverPatientRepository caregiverPatientRepository;

    public CaregiverLinkService(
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

    @Transactional(readOnly = true)
    public List<LinkedPatientResponse> getLinkedPatients(String caregiverUsername) {
        Caregiver caregiver = getCaregiverByUsername(caregiverUsername);
        return caregiverPatientRepository.findByCaregiverId(caregiver.getId())
                .stream()
                .map(this::toLinkedPatientResponse)
                .toList();
    }

    @Transactional
    public LinkedPatientResponse linkPatient(String caregiverUsername, LinkPatientRequest request) {
        Caregiver caregiver = getCaregiverByUsername(caregiverUsername);
        Patient patient = patientRepository.findByIdentifier(request.patientIdentifier())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No patient account found with that username or email."
                ));

        if (caregiverPatientRepository.existsByCaregiverIdAndPatientId(caregiver.getId(), patient.getId())) {
            throw new ApiException(HttpStatus.CONFLICT, "This patient is already linked to your account.");
        }

        boolean isFirstCaregiver = caregiverPatientRepository.findByPatientId(patient.getId()).isEmpty();
        String relationship = (request.relationship() != null && !request.relationship().isBlank())
                ? request.relationship().trim()
                : "Caregiver";

        CaregiverPatient link = new CaregiverPatient();
        link.setCaregiver(caregiver);
        link.setPatient(patient);
        link.setRelationship(relationship);
        link.setPrimaryCaregiver(isFirstCaregiver);
        link = caregiverPatientRepository.save(link);

        return toLinkedPatientResponse(link);
    }

    @Transactional
    public LinkedPatientResponse updatePatientProfile(
            String caregiverUsername,
            Long patientId,
            PatientProfileUpdateRequest request
    ) {
        Caregiver caregiver = getCaregiverByUsername(caregiverUsername);
        CaregiverPatient link = caregiverPatientRepository.findByCaregiverIdAndPatientId(caregiver.getId(), patientId)
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "You are not linked to this patient."));
        Patient patient = link.getPatient();
        patient.setBloodGroup(request.bloodGroup() != null && !request.bloodGroup().isBlank() ? request.bloodGroup().trim() : null);
        patient.setEmergencyContact(request.emergencyContact() != null && !request.emergencyContact().isBlank() ? request.emergencyContact().trim() : null);
        patient.setNotes(request.notes() != null && !request.notes().isBlank() ? request.notes().trim() : null);
        patientRepository.save(patient);
        return toLinkedPatientResponse(link);
    }

    @Transactional
    public void unlinkPatient(String caregiverUsername, Long patientId) {
        Caregiver caregiver = getCaregiverByUsername(caregiverUsername);
        CaregiverPatient link = caregiverPatientRepository.findByCaregiverIdAndPatientId(caregiver.getId(), patientId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Patient link not found."));
        caregiverPatientRepository.delete(link);
    }

    @Transactional(readOnly = true)
    public List<LinkedCaregiverResponse> getLinkedCaregivers(String patientUsername) {
        Patient patient = getPatientByUsername(patientUsername);
        return caregiverPatientRepository.findByPatientId(patient.getId())
                .stream()
                .map(link -> {
                    Caregiver c = link.getCaregiver();
                    User u = c.getUser();
                    return new LinkedCaregiverResponse(
                            c.getId(),
                            u.getId(),
                            u.getUsername(),
                            c.getFullName(),
                            u.getEmail(),
                            c.getPhone(),
                            link.getRelationship(),
                            link.isPrimaryCaregiver()
                    );
                })
                .toList();
    }

    private Caregiver getCaregiverByUsername(String username) {
        User user = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
        return caregiverRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Caregiver profile not found."));
    }

    private Patient getPatientByUsername(String username) {
        User user = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
        return patientRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Patient profile not found."));
    }

    private LinkedPatientResponse toLinkedPatientResponse(CaregiverPatient link) {
        Patient p = link.getPatient();
        User u = p.getUser();
        return new LinkedPatientResponse(
                p.getId(),
                u.getId(),
                u.getUsername(),
                p.getFullName(),
                u.getEmail(),
                p.getAge(),
                p.getBloodGroup(),
                p.getEmergencyContact(),
                p.getNotes(),
                link.getRelationship(),
                link.isPrimaryCaregiver(),
                link.getCreatedAt()
        );
    }
}
