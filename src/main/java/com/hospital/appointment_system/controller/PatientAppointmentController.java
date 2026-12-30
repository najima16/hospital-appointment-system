package com.hospital.appointment_system.controller;




import org.springframework.dao.DataAccessException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hospital.appointment_system.entity.Appointment;
import com.hospital.appointment_system.entity.Doctor;
import com.hospital.appointment_system.entity.Patient;
import com.hospital.appointment_system.service.AppointmentService;
import com.hospital.appointment_system.service.DoctorService;
import com.hospital.appointment_system.service.PatientService;
import com.hospital.appointment_system.service.TimeSlotService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/patient")
public class PatientAppointmentController {

    private final PatientService patientService;
    private final DoctorService doctorService;
    private final TimeSlotService timeSlotService;
    private final AppointmentService appointmentService;

    public PatientAppointmentController(PatientService patientService,
                                        DoctorService doctorService,
                                        TimeSlotService timeSlotService,
                                        AppointmentService appointmentService) {
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.timeSlotService = timeSlotService;
        this.appointmentService = appointmentService;
    }

    // Show free slots for a doctor on a date
    @GetMapping("/book/{doctorId}")
    public String bookingPage(@PathVariable Long doctorId,
                              @RequestParam(required = false)
                              @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                              Model model) {
        Doctor doctor = doctorService.getById(doctorId);
        LocalDate today = LocalDate.now();
        LocalDate selectedDate = (date != null && !date.isBefore(today)) ? date : today;

        List<LocalDate> nextSevenDays = IntStream.range(0, 7)
                .mapToObj(i -> today.plusDays(i))
                .toList();

        model.addAttribute("doctor", doctor);
        model.addAttribute("selectedDate", selectedDate);
        model.addAttribute("dates", nextSevenDays);
        model.addAttribute("slots", timeSlotService.getAvailableSlots(doctorId, selectedDate));
        return "book";
    }

    // Book the chosen slot
    @PostMapping("/book")
    public String book(@RequestParam Long slotId,
                       @RequestParam Long doctorId,
                       @RequestParam String date,
                       Authentication authentication,
                       RedirectAttributes redirectAttributes) {
        Patient patient = patientService.getByEmail(authentication.getName());
        try {
            Appointment appointment = appointmentService.book(patient, slotId);
            String when = appointment.getAppointmentDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
                    + " at " + appointment.getStartTime().format(DateTimeFormatter.ofPattern("hh:mm a"));
            redirectAttributes.addFlashAttribute("success",
                    "Appointment booked for " + when + ". Your token number is " + appointment.getTokenNumber() + ".");
            return "redirect:/patient/appointments";
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (DataAccessException e) {
            // optimistic lock or unique constraint: someone booked at the same moment
            redirectAttributes.addFlashAttribute("error",
                    "Sorry, this slot was just booked by someone else. Please choose another.");
        }
        return "redirect:/patient/book/" + doctorId + "?date=" + date;
    }

    // List my appointments
    @GetMapping("/appointments")
    public String myAppointments(Authentication authentication, Model model) {
        Patient patient = patientService.getByEmail(authentication.getName());
        model.addAttribute("appointments", appointmentService.getPatientAppointments(patient.getId()));
        model.addAttribute("now", java.time.LocalDateTime.now());
        return "my-appointments";
    }

    // Cancel an appointment
    @PostMapping("/appointments/{id}/cancel")
    public String cancel(@PathVariable Long id,
                         Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        Patient patient = patientService.getByEmail(authentication.getName());
        try {
            appointmentService.cancel(id, patient);
            redirectAttributes.addFlashAttribute("success", "Appointment cancelled. The slot is now free for others.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/patient/appointments";
    }
}
