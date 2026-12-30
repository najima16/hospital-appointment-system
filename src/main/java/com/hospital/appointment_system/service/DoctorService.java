package com.hospital.appointment_system.service;



import org.springframework.stereotype.Service;

import com.hospital.appointment_system.entity.Doctor;
import com.hospital.appointment_system.repository.DoctorRepository;

import java.util.List;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    public Doctor getByEmail(String email) {
        return doctorRepository.findByUserEmail(email)
                .orElseThrow(() -> new IllegalStateException("Doctor profile not found for: " + email));
    }
    public Doctor getById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));
    }

    
}
