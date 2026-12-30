package com.hospital.appointment_system.config;



import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.hospital.appointment_system.entity.Doctor;
import com.hospital.appointment_system.entity.Patient;
import com.hospital.appointment_system.entity.TimeSlot;
import com.hospital.appointment_system.entity.User;
import com.hospital.appointment_system.repository.DoctorRepository;
import com.hospital.appointment_system.repository.PatientRepository;
import com.hospital.appointment_system.repository.TimeSlotRepository;
import com.hospital.appointment_system.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.hospital.appointment_system.entity.Role;

@Component
public class DataInitializer implements CommandLineRunner {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final TimeSlotRepository timeSlotRepository;
   

    public DataInitializer(UserRepository userRepository,
                           DoctorRepository doctorRepository,
                           PatientRepository patientRepository,
                           TimeSlotRepository timeSlotRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return; // data already loaded, don't add it again
        }

        createUser("Admin", "admin@citycare.com", "admin123", "9000000000", Role.ADMIN);

        Doctor d1 = createDoctor("Dr. Ananya Rao", "ananya@citycare.com",
                "General Physician", "MBBS, MD", 12, "500");
        Doctor d2 = createDoctor("Dr. Vikram Reddy", "vikram@citycare.com",
                "Cardiologist", "MBBS, DM Cardiology", 15, "900");
        Doctor d3 = createDoctor("Dr. Sneha Iyer", "sneha@citycare.com",
                "Pediatrician", "MBBS, DCH", 8, "600");

        for (Doctor doctor : List.of(d1, d2, d3)) {
            createSlots(doctor);
        }

        User patientUser = createUser("Ravi Kumar", "ravi@example.com", "ravi123",
                "9876543210", Role.PATIENT);
        Patient patient = new Patient();
        patient.setUser(patientUser);
        patient.setDateOfBirth(LocalDate.of(1998, 5, 14));
        patient.setGender("Male");
        patient.setBloodGroup("B+");
        patientRepository.save(patient);

        System.out.println(">>> Sample data loaded successfully");
    }

    private User createUser(String name, String email, String password, String phone, Role role) {
        User user = new User();
        user.setFullName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setPhone(phone);
        user.setRole(role);
        return userRepository.save(user);
    }

    private Doctor createDoctor(String name, String email, String specialization,
                                String qualification, int experience, String fee) {
        User user = createUser(name, email, "doctor123", "9000000001", Role.DOCTOR);
        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setSpecialization(specialization);
        doctor.setQualification(qualification);
        doctor.setExperienceYears(experience);
        doctor.setConsultationFee(new BigDecimal(fee));
        return doctorRepository.save(doctor);
    }

    // Creates 15-minute slots from 10:00 to 12:00 for today and the next 2 days
    private void createSlots(Doctor doctor) {
        for (int day = 0; day < 3; day++) {
            LocalDate date = LocalDate.now().plusDays(day);
            LocalTime time = LocalTime.of(10, 0);
            while (time.isBefore(LocalTime.of(12, 0))) {
                TimeSlot slot = new TimeSlot();
                slot.setDoctor(doctor);
                slot.setSlotDate(date);
                slot.setStartTime(time);
                slot.setEndTime(time.plusMinutes(15));
                timeSlotRepository.save(slot);
                time = time.plusMinutes(15);
            }
        }
    }
}
