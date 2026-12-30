package com.hospital.appointment_system.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.appointment_system.entity.Doctor;

import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Optional<Doctor> findByUserId(Long userId);

    List<Doctor> findBySpecialization(String specialization);

    Optional<Doctor> findByUserEmail(String email);

    

}

