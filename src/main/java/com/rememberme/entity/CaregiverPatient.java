package com.rememberme.entity;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Join entity linking caregivers and patients (many-to-many with relationship metadata).
 */
@Entity
@Table(
    name = "caregiver_patients",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_caregiver_patient", columnNames = {"caregiver_id", "patient_id"})
    }
)
public class CaregiverPatient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "caregiver_id", nullable = false)
    private Caregiver caregiver;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(nullable = false, length = 60)
    private String relationship = "Caregiver";

    @Column(name = "primary_caregiver", nullable = false)
    private boolean primaryCaregiver = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Caregiver getCaregiver() { return caregiver; }
    public void setCaregiver(Caregiver caregiver) { this.caregiver = caregiver; }
    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
    public String getRelationship() { return relationship; }
    public void setRelationship(String relationship) { this.relationship = relationship; }
    public boolean isPrimaryCaregiver() { return primaryCaregiver; }
    public void setPrimaryCaregiver(boolean primaryCaregiver) { this.primaryCaregiver = primaryCaregiver; }
    public Instant getCreatedAt() { return createdAt; }
}
