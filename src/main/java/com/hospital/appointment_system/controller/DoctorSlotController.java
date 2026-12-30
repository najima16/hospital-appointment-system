package com.hospital.appointment_system.controller;


import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hospital.appointment_system.dto.SlotForm;
import com.hospital.appointment_system.entity.Doctor;
import com.hospital.appointment_system.service.DoctorService;
import com.hospital.appointment_system.service.TimeSlotService;

import java.time.LocalDate;
import java.time.LocalTime;

@Controller
@RequestMapping("/doctor/slots")
public class DoctorSlotController {

    private final DoctorService doctorService;
    private final TimeSlotService timeSlotService;

    public DoctorSlotController(DoctorService doctorService, TimeSlotService timeSlotService) {
        this.doctorService = doctorService;
        this.timeSlotService = timeSlotService;
    }

    // Show slots for a date (today by default)
    @GetMapping
    public String viewSlots(@RequestParam(required = false)
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                            Authentication authentication, Model model) {
        Doctor doctor = doctorService.getByEmail(authentication.getName());
        LocalDate selectedDate = (date != null) ? date : LocalDate.now();

        SlotForm form = new SlotForm();
        form.setSlotDate(selectedDate);
        form.setStartTime(LocalTime.of(10, 0));
        form.setEndTime(LocalTime.of(13, 0));
        model.addAttribute("form", form);

        addPageData(model, doctor, selectedDate);
        return "doctor-slots";
    }

    // Generate slots from the form
    @PostMapping("/generate")
    public String generateSlots(@Valid @ModelAttribute("form") SlotForm form,
                                BindingResult result,
                                Authentication authentication,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (form.getStartTime() != null && form.getEndTime() != null
                && !form.getStartTime().isBefore(form.getEndTime())) {
            result.rejectValue("endTime", "order", "End time must be after start time");
        }

        Doctor doctor = doctorService.getByEmail(authentication.getName());

        if (result.hasErrors()) {
            LocalDate date = (form.getSlotDate() != null) ? form.getSlotDate() : LocalDate.now();
            addPageData(model, doctor, date);
            return "doctor-slots";
        }

        TimeSlotService.GenerationResult outcome = timeSlotService.generateSlots(doctor, form);

        String message = outcome.created() + " slot(s) created";
        if (outcome.skipped() > 0) {
            message += ", " + outcome.skipped() + " skipped (overlapping or in the past)";
        }
        redirectAttributes.addFlashAttribute("success", message);

        return "redirect:/doctor/slots?date=" + form.getSlotDate();
    }

    // Delete a free slot
    @PostMapping("/{id}/delete")
    public String deleteSlot(@PathVariable Long id,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        Doctor doctor = doctorService.getByEmail(authentication.getName());
        try {
            timeSlotService.deleteSlot(id, doctor);
            redirectAttributes.addFlashAttribute("success", "Slot deleted");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/doctor/slots?date=" + date;
    }

    private void addPageData(Model model, Doctor doctor, LocalDate date) {
        model.addAttribute("doctor", doctor);
        model.addAttribute("selectedDate", date);
        model.addAttribute("slots", timeSlotService.getSlots(doctor.getId(), date));
    }
}

