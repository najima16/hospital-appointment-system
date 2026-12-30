package com.hospital.appointment_system.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.appointment_system.entity.Appointment;
import com.hospital.appointment_system.entity.AppointmentStatus;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByPatientIdOrderByAppointmentDateDescStartTimeDesc(Long patientId);

    List<Appointment> findByDoctorIdAndAppointmentDateOrderByStartTime(Long doctorId, LocalDate date);

    long countByDoctorIdAndAppointmentDate(Long doctorId, LocalDate date);

    boolean existsByPatientIdAndDoctorIdAndAppointmentDateAndStatusNot(
            Long patientId, Long doctorId, LocalDate date, AppointmentStatus status);
}