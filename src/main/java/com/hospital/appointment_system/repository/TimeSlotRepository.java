package com.hospital.appointment_system.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.appointment_system.entity.TimeSlot;

import java.time.LocalDate;
import java.util.List;

public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

    List<TimeSlot> findByDoctorIdAndSlotDateAndBookedFalseOrderByStartTime(Long doctorId, LocalDate slotDate);

    List<TimeSlot> findByDoctorIdAndSlotDateOrderByStartTime(Long doctorId, LocalDate slotDate);
}