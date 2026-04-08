package com.elsderremapp.remiapp.scheduler;

import com.elsderremapp.remiapp.model.Medicine;
import com.elsderremapp.remiapp.model.ReminderLog;
import com.elsderremapp.remiapp.model.ReminderStatus;
import com.elsderremapp.remiapp.repository.MedicineRepository;
import com.elsderremapp.remiapp.repository.ReminderLogRepository;
import com.elsderremapp.remiapp.service.FirebaseService;
import org.springframework.data.repository.CrudRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReminderScheduler {

    private final MedicineRepository medicineRepository;
    private final ReminderLogRepository reminderLogRepository;
    private final FirebaseService firebaseService;

    /*
     * Generate reminder exactly at medicine time
     */
    @Scheduled(cron = "0 * * * * *") // every minute
    @Transactional
    public void generateReminders() {

        LocalDateTime now = LocalDateTime.now()
                .withSecond(0)
                .withNano(0);

        LocalDate today = now.toLocalDate();

        List<Medicine> medicines = medicineRepository.findAll();

        for (Medicine medicine : medicines) {

            // ✅ check date range
            if (!isWithinDateRange(medicine, today)) {
                continue;
            }

            // ✅ check frequency match
            if (!shouldTriggerToday(medicine, today)) {
                continue;
            }

            LocalDateTime scheduledDateTime =
                    LocalDateTime.of(today, medicine.getTime());

            // ✅ prevent duplicate reminders
            if (!alreadyLogged(medicine.getId(), scheduledDateTime)
                    && scheduledDateTime.equals(now)) {

                ReminderLog reminderLog = ReminderLog.builder()
                        .elder(medicine.getUser())
                        .medicine(medicine)
                        .scheduledTime(scheduledDateTime)
                        .status(ReminderStatus.PENDING)
                        .build();

                reminderLogRepository.save(reminderLog);

                log.info("Reminder created for medicine: {}",
                        medicine.getMedicineName());

                // 🔜 Next step (Firebase integration)
                if(medicine.getUser().getDeviceToken()!=null) {
                    firebaseService.notifyElder(reminderLog);
                }
            }
        }
    }


    /*
     * Mark reminders MISSED after 30 minutes
     */
    @Scheduled(cron = "0 * * * * *")
    @Transactional
    public void markMissedReminders() {

        LocalDateTime now = LocalDateTime.now()
                .withSecond(0)
                .withNano(0);

        List<ReminderLog> pendingReminders =
                reminderLogRepository
                        .findByStatusAndScheduledTimeBefore(
                                ReminderStatus.PENDING,
                                now.minusMinutes(2)
                        );

        for (ReminderLog reminderLog : pendingReminders) {

            reminderLog.setStatus(ReminderStatus.MISSED);

            reminderLogRepository.save(reminderLog);

            log.info("Reminder marked MISSED for medicine: {}",
                    reminderLog.getMedicine().getMedicineName());

            // 🔜 Next step (Firebase integration)
                firebaseService.notifyCaregiver(reminderLog);
                log.info("Sending Miised alert to caregiver ");
        }
    }


    /*
     * Check medicine active date range
     */
    private boolean isWithinDateRange(
            Medicine medicine,
            LocalDate today
    ) {

        if (medicine.getStartDate() != null &&
                today.isBefore(medicine.getStartDate())) {
            return false;
        }

        if (medicine.getEndDate() != null &&
                today.isAfter(medicine.getEndDate())) {
            return false;
        }

        return true;
    }


    /*
     * Check frequency match
     */
    private boolean shouldTriggerToday(
            Medicine medicine,
            LocalDate today
    ) {

        if (medicine.getFrequency() == null) {
            return false;
        }

        switch (medicine.getFrequency()) {

            case DAILY:
                return true;

            case WEEKLY:
                return medicine.getStartDate() != null &&
                        medicine.getStartDate()
                                .getDayOfWeek()
                                .equals(today.getDayOfWeek());

            case MONTHLY:
                return medicine.getStartDate() != null &&
                        medicine.getStartDate()
                                .getDayOfMonth() == today.getDayOfMonth();

            default:
                return false;
        }
    }


    /*
     * Prevent duplicate reminder creation
     */
    private boolean alreadyLogged(
            Long medicineId,
            LocalDateTime scheduledTime
    ) {

        return reminderLogRepository
                .existsByMedicineIdAndScheduledTimeBetween(
                        medicineId,
                        scheduledTime.minusMinutes(1),
                        scheduledTime.plusMinutes(1)
                );
    }
}