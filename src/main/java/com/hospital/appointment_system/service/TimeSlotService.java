package com.hospital.appointment_system.service;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hospital.appointment_system.dto.SlotForm;
import com.hospital.appointment_system.entity.Doctor;
import com.hospital.appointment_system.entity.TimeSlot;
import com.hospital.appointment_system.repository.TimeSlotRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class TimeSlotService {

    // A small class to return two numbers at once
    public record GenerationResult(int created, int skipped) {}

    private final TimeSlotRepository timeSlotRepository;

    public TimeSlotService(TimeSlotRepository timeSlotRepository) {
        this.timeSlotRepository = timeSlotRepository;
    }

    public List<TimeSlot> getSlots(Long doctorId, LocalDate date) {
        return timeSlotRepository.findByDoctorIdAndSlotDateOrderByStartTime(doctorId, date);
    }

    @Transactional
    public GenerationResult generateSlots(Doctor doctor, SlotForm form) {
        List<TimeSlot> existing = getSlots(doctor.getId(), form.getSlotDate());
        LocalDateTime now = LocalDateTime.now();
        int duration = form.getDurationMinutes();
        int created = 0;
        int skipped = 0;

        LocalTime start = form.getStartTime();
        while (true) {
            LocalTime end = start.plusMinutes(duration);

            // stop if the slot would go past the end time (or past midnight)
            if (end.isBefore(start) || end.isAfter(form.getEndTime())) {
                break;
            }

            boolean inPast = LocalDateTime.of(form.getSlotDate(), start).isBefore(now);

            if (inPast || overlaps(existing, start, end)) {
                skipped++;
            } else {
                TimeSlot slot = new TimeSlot();
                slot.setDoctor(doctor);
                slot.setSlotDate(form.getSlotDate());
                slot.setStartTime(start);
                slot.setEndTime(end);
                timeSlotRepository.save(slot);
                created++;
            }

            start = end;
        }

        return new GenerationResult(created, skipped);
    }

    @Transactional
    public void deleteSlot(Long slotId, Doctor doctor) {
        TimeSlot slot = timeSlotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));

        if (!slot.getDoctor().getId().equals(doctor.getId())) {
            throw new IllegalArgumentException("You can only delete your own slots");
        }
        if (slot.isBooked()) {
            throw new IllegalStateException("Booked slots cannot be deleted");
        }

        timeSlotRepository.delete(slot);
    }

    // Two time ranges overlap if one starts before the other ends, and ends after the other starts
    private boolean overlaps(List<TimeSlot> existing, LocalTime start, LocalTime end) {
        return existing.stream().anyMatch(slot ->
                start.isBefore(slot.getEndTime()) && end.isAfter(slot.getStartTime()));
    }

     public List<TimeSlot> getAvailableSlots(Long doctorId, LocalDate date) {
        LocalDateTime now = LocalDateTime.now();
        return timeSlotRepository.findByDoctorIdAndSlotDateAndBookedFalseOrderByStartTime(doctorId, date)
                .stream()
                .filter(slot -> LocalDateTime.of(slot.getSlotDate(), slot.getStartTime()).isAfter(now))
                .toList();
    }
}
