package com.hospital.appointment_system.service;


import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hospital.appointment_system.dto.RegistrationForm;
import com.hospital.appointment_system.entity.Patient;
import com.hospital.appointment_system.entity.Role;
import com.hospital.appointment_system.entity.User;
import com.hospital.appointment_system.repository.PatientRepository;
import com.hospital.appointment_system.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PatientRepository patientRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found: " + email));
    }

    @Transactional
    public void registerPatient(RegistrationForm form) {
        if (userRepository.existsByEmail(form.getEmail())) {
            throw new IllegalArgumentException("An account with this email already exists");
        }

        User user = new User();
        user.setFullName(form.getFullName());
        user.setEmail(form.getEmail());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setPhone(form.getPhone());
        user.setRole(Role.PATIENT);
        userRepository.save(user);

        Patient patient = new Patient   ();
        patient.setUser(user);
        patient.setDateOfBirth(form.getDateOfBirth());
        patient.setGender(form.getGender());
        patient.setBloodGroup(form.getBloodGroup());
        patientRepository.save(patient);
    }
}