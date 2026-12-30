package com.hospital.appointment_system.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hospital.appointment_system.entity.Appointment;
import com.hospital.appointment_system.entity.AppointmentStatus;
import com.hospital.appointment_system.entity.Doctor;
import com.hospital.appointment_system.entity.Patient;
import com.hospital.appointment_system.entity.TimeSlot;
import com.hospital.appointment_system.repository.AppointmentRepository;
import com.hospital.appointment_system.repository.TimeSlotRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final TimeSlotRepository timeSlotRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              TimeSlotRepository timeSlotRepository) {
        this.appointmentRepository = appointmentRepository;
        this.timeSlotRepository = timeSlotRepository;
    }

    @Transactional
    public Appointment book(Patient patient, Long slotId) {
        TimeSlot slot = timeSlotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));

        // Rule 1: slot must be free
        if (slot.isBooked()) {
            throw new IllegalStateException("Sorry, this slot was just booked. Please choose another.");
        }

        // Rule 2: slot must be in the future
        LocalDateTime slotStart = LocalDateTime.of(slot.getSlotDate(), slot.getStartTime());
        if (!slotStart.isAfter(LocalDateTime.now())) {
            throw new IllegalStateException("This slot has already started or passed.");
        }

        // Rule 3: one active appointment per doctor per day for each patient
        Doctor doctor = slot.getDoctor();
        boolean alreadyBooked = appointmentRepository.existsByPatientIdAndDoctorIdAndAppointmentDateAndStatusNot(
                patient.getId(), doctor.getId(), slot.getSlotDate(), AppointmentStatus.CANCELED);
        if (alreadyBooked) {
            throw new IllegalStateException("You already have an appointment with this doctor on this day.");
        }

        // Token = number of bookings for this doctor that day + 1
        int token = (int) appointmentRepository.countByDoctorIdAndAppointmentDate(
                doctor.getId(), slot.getSlotDate()) + 1;

        slot.setBooked(true);
        timeSlotRepository.save(slot);

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setSlot(slot);
        appointment.setAppointmentDate(slot.getSlotDate());
        appointment.setStartTime(slot.getStartTime());
        appointment.setTokenNumber(token);
        appointment.setStatus(AppointmentStatus.BOOKED);
        return appointmentRepository.save(appointment);
    }

    @Transactional
    public void cancel(Long appointmentId, Patient patient) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));

        if (!appointment.getPatient().getId().equals(patient.getId())) {
            throw new IllegalArgumentException("You can only cancel your own appointments.");
        }
        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new IllegalStateException("Only booked appointments can be cancelled.");
        }
        LocalDateTime start = LocalDateTime.of(appointment.getAppointmentDate(), appointment.getStartTime());
        if (!start.isAfter(LocalDateTime.now())) {
            throw new IllegalStateException("Past appointments cannot be cancelled.");
        }

        // Release the slot so someone else can book it
        TimeSlot slot = appointment.getSlot();
        if (slot != null) {
            slot.setBooked(false);
            timeSlotRepository.save(slot);
        }
        appointment.setSlot(null);
        appointment.setStatus(AppointmentStatus.CANCELED);
        appointmentRepository.save(appointment);
    }

    public List<Appointment> getPatientAppointments(Long patientId) {
        return appointmentRepository.findByPatientIdOrderByAppointmentDateDescStartTimeDesc(patientId);
    }
}

