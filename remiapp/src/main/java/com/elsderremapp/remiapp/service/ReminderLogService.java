package com.elsderremapp.remiapp.service;

import com.elsderremapp.remiapp.dto.ReminderLogRequestDTO;
import com.elsderremapp.remiapp.dto.ReminderLogResponseDTO;
import com.elsderremapp.remiapp.exception.BadRequestException;
import com.elsderremapp.remiapp.exception.ResourceNotFoundException;
import com.elsderremapp.remiapp.model.Medicine;
import com.elsderremapp.remiapp.model.ReminderLog;
import com.elsderremapp.remiapp.model.ReminderStatus;
import com.elsderremapp.remiapp.model.User;
import com.elsderremapp.remiapp.repository.MedicineRepository;
import com.elsderremapp.remiapp.repository.ReminderLogRepository;
import com.elsderremapp.remiapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ReminderLogService {

    private final ReminderLogRepository reminderLogRepository;
    private final MedicineRepository medicineRepository;

    // ================= CREATE LOG =================
    public ReminderLogResponseDTO createLog(
            ReminderLogRequestDTO request,
            User user
    ) {

        Medicine medicine = medicineRepository
                .findByIdAndUserId(
                        request.getMedicineId(),
                        user.getId()
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Medicine not found or access denied"
                        ));

        LocalDateTime scheduledTime;

        try {

            scheduledTime =
                    LocalDateTime.parse(request.getScheduledTime());

        } catch (Exception e) {

            throw new BadRequestException(
                    "Invalid datetime format. Use YYYY-MM-DDTHH:mm:ss"
            );
        }

        ReminderLog reminderLog = ReminderLog.builder()
                .elder(user)
                .medicine(medicine)
                .scheduledTime(scheduledTime)
                .status(ReminderStatus.PENDING)
                .build();

        return mapToResponse(
                reminderLogRepository.save(reminderLog)
        );
    }


    /*
     * UPDATE STATUS (ENUM SAFE VERSION)
     */
    public ReminderLogResponseDTO updateStatus(
            Long logId,
            ReminderStatus status,
            User user
    ) {

        ReminderLog log = reminderLogRepository
                .findById(logId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Reminder log not found"
                        ));

        if (!log.getElder().getId().equals(user.getId())) {

            throw new BadRequestException(
                    "You cannot modify this reminder"
            );
        }

        log.setStatus(status);

        if (status == ReminderStatus.TAKEN) {

            log.setTakenTime(LocalDateTime.now());
        }

        return mapToResponse(
                reminderLogRepository.save(log)
        );
    }


    /*
     * RESPONSE DTO MAPPER
     */
    private ReminderLogResponseDTO mapToResponse(
            ReminderLog log
    ) {

        return ReminderLogResponseDTO.builder()
                .id(log.getId())
                .scheduledTime(log.getScheduledTime().toString())
                .status(log.getStatus().name())
                .takenTime(
                        log.getTakenTime() != null
                                ? log.getTakenTime().toString()
                                : null
                )
                .build();
    }
}
