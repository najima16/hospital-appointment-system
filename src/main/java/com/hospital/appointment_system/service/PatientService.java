package com.hospital.appointment_system.service;

import org.springframework.stereotype.Service;

import com.hospital.appointment_system.entity.Patient;
import com.hospital.appointment_system.repository.PatientRepository;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public Patient getByEmail(String email) {
        return patientRepository.findByUserEmail(email)
                .orElseThrow(() -> new IllegalStateException("Patient profile not found for: " + email));
    }
}
