package com.elsderremapp.remiapp.controller;


import com.elsderremapp.remiapp.dto.ReminderResponseDTO;
import com.elsderremapp.remiapp.model.User;
import com.elsderremapp.remiapp.service.CaregiverReminderService;
import com.elsderremapp.remiapp.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/caregiver/reminders")
@RequiredArgsConstructor
public class CaregiverReminderController {

    private final CaregiverReminderService caregiverReminderService;
    private final CurrentUserService currentUserService;


    /*
     * Get missed reminders for caregiver dashboard
     */
    @GetMapping("/missed")
    @PreAuthorize("hasRole('CAREGIVER')")
    public ResponseEntity<List<ReminderResponseDTO>> getMissedReminders() {

        User caregiver = currentUserService.getCurrentUser();

        return ResponseEntity.ok(caregiverReminderService
                .getMissedRemindersForCaregiver(caregiver));
    }
}
