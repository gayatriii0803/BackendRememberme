package com.rememberme.repository;

import com.rememberme.entity.MemoryCategory;
import com.rememberme.entity.PatientMemory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PatientMemoryRepository extends JpaRepository<PatientMemory, Long> {
    List<PatientMemory> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    List<PatientMemory> findByPatientIdAndCategoryOrderByCreatedAtDesc(Long patientId, MemoryCategory category);
    Optional<PatientMemory> findByIdAndPatientId(Long id, Long patientId);
}
