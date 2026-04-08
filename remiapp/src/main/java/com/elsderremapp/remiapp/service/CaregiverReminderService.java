package com.elsderremapp.remiapp.service;


import com.elsderremapp.remiapp.dto.ReminderResponseDTO;
import com.elsderremapp.remiapp.model.CaregiverLink;
import com.elsderremapp.remiapp.model.ReminderLog;
import com.elsderremapp.remiapp.model.ReminderStatus;
import com.elsderremapp.remiapp.model.User;
import com.elsderremapp.remiapp.repository.CaregiverLinkRepository;
import com.elsderremapp.remiapp.repository.ReminderLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CaregiverReminderService {
    private final ReminderLogRepository reminderLogRepository;
    private final CaregiverLinkRepository caregiverLinkRepository;
    public List<ReminderResponseDTO> getMissedRemindersForCaregiver(
            User caregiver
    ) {
       List<CaregiverLink> links = caregiverLinkRepository.findByCaregiver(caregiver);

       List<Long>  elderIds = links.stream().map(link ->link.getElder().getId()).toList();

        List<ReminderLog> missedReminders =
                reminderLogRepository
                        .findByElderIdInAndStatusOrderByScheduledTimeDesc(elderIds,
                                ReminderStatus.MISSED
                        );

        return missedReminders.stream()
                .map(log -> new ReminderResponseDTO(
                        log.getId(),
                        log.getMedicine().getId(),
                        log.getMedicine().getMedicineName(),
                        log.getScheduledTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                        log.getStatus()
                ))
                .toList();
    }

}
