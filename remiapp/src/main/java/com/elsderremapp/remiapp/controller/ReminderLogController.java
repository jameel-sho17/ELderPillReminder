package com.elsderremapp.remiapp.controller;

import com.elsderremapp.remiapp.dto.ReminderLogRequestDTO;
import com.elsderremapp.remiapp.dto.ReminderLogResponseDTO;
import com.elsderremapp.remiapp.model.ReminderLog;
import com.elsderremapp.remiapp.model.ReminderStatus;
import com.elsderremapp.remiapp.model.User;
import com.elsderremapp.remiapp.service.CurrentUserService;
import com.elsderremapp.remiapp.service.ReminderLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("api/reminder-logs")
@RequiredArgsConstructor
public class ReminderLogController {
    private final ReminderLogService reminderLogService;
    private final CurrentUserService currentUserService;

    // ================= CREATE REMINDER LOG =================
    @PostMapping
    public ReminderLogResponseDTO createReminderLog(
            @RequestBody ReminderLogRequestDTO request
    ) {

        User user = currentUserService.getCurrentUser();

        return reminderLogService.createLog(
                request,
                user
        );
    }


    /*
     * UPDATE STATUS
     */
    @PatchMapping("/{logId}")
    public ReminderLogResponseDTO updateStatus(
            @PathVariable Long logId,
            @RequestParam ReminderStatus status
    ) {

        User user = currentUserService.getCurrentUser();

        return reminderLogService.updateStatus(
                logId,
                status,
                user
        );
    }
}
