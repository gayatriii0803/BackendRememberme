package com.rememberme.repository;

import com.rememberme.entity.CaregiverPatient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CaregiverPatientRepository extends JpaRepository<CaregiverPatient, Long> {
    List<CaregiverPatient> findByCaregiverId(Long caregiverId);
    List<CaregiverPatient> findByPatientId(Long patientId);
    Optional<CaregiverPatient> findByCaregiverIdAndPatientId(Long caregiverId, Long patientId);
    boolean existsByCaregiverIdAndPatientId(Long caregiverId, Long patientId);
}
