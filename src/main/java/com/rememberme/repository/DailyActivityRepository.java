package com.rememberme.repository;

import com.rememberme.entity.DailyActivity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DailyActivityRepository extends JpaRepository<DailyActivity, Long> {
    List<DailyActivity> findByPatientIdOrderByScheduledTimeAscIdAsc(Long patientId);
    Optional<DailyActivity> findByIdAndPatientId(Long id, Long patientId);
}
