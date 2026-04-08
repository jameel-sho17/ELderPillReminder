package com.elsderremapp.remiapp.controller;

import com.elsderremapp.remiapp.dto.ReminderResponseDTO;
import com.elsderremapp.remiapp.model.ReminderLog;
import com.elsderremapp.remiapp.model.ReminderStatus;
import com.elsderremapp.remiapp.model.User;
import com.elsderremapp.remiapp.repository.ReminderLogRepository;
import com.elsderremapp.remiapp.scheduler.ReminderScheduler;
import com.elsderremapp.remiapp.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reminders")
@RequiredArgsConstructor
public class ReminderController {
    private final ReminderLogRepository reminderLogRepository;
    private final ReminderScheduler reminderScheduler;
    private final CurrentUserService currentUserService;

    /*
     * Get reminders by elder
     */
    @GetMapping("/my")
    public List<ReminderResponseDTO> getRemindersByElder() {

        User user = currentUserService.getCurrentUser();

        return reminderLogRepository
                .findByElderIdOrderByScheduledTimeDesc(user.getId())
                .stream()
                .map(log -> new ReminderResponseDTO(
                        log.getId(),
                        log.getMedicine().getId(),
                        log.getMedicine().getMedicineName(),
                        log.getScheduledTime().toString(),
                        log.getStatus()
                ))
                .toList();
    }


    /*
     * Get reminders by status
     */
    @GetMapping("/my/status/{status}")
    public List<ReminderResponseDTO> getRemindersByStatus(
            @PathVariable ReminderStatus status
    ) {

        User user = currentUserService.getCurrentUser();

        return reminderLogRepository
                .findByElderIdAndStatus(user.getId(), status)
                .stream()
                .map(log -> new ReminderResponseDTO(
                        log.getId(),
                        log.getMedicine().getId(),
                        log.getMedicine().getMedicineName(),
                        log.getScheduledTime().toString(),
                        log.getStatus()
                ))
                .toList();
    }


    /*
     * Manual scheduler trigger (Testing only)
     */
    @PostMapping("/trigger/generate")
    public String triggerGenerate() {

        reminderScheduler.generateReminders();

        return "Reminder generation triggered manually.";
    }


    /*
     * Manual missed-check trigger (Testing only)
     */
    @PostMapping("/trigger/missed")
    public String triggerMissed() {

        reminderScheduler.markMissedReminders();

        return "Missed reminder check triggered manually.";
    }
 }

