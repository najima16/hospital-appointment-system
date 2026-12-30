package com.hospital.appointment_system.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.appointment_system.entity.Prescription;

import java.util.Optional;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    Optional<Prescription> findByAppointmentId(Long appointmentId);
}
