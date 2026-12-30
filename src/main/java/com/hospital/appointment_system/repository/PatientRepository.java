package com.hospital.appointment_system.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.appointment_system.entity.Patient;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByUserId(Long userId);

    Optional<Patient> findByUserEmail(String email);
}
