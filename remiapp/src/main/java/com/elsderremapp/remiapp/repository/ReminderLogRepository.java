package com.elsderremapp.remiapp.repository;

import com.elsderremapp.remiapp.model.ReminderLog;
import com.elsderremapp.remiapp.model.ReminderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReminderLogRepository extends JpaRepository<ReminderLog, Long> {
    List<ReminderLog> findByElderIdOrderByScheduledTimeDesc(
            Long elderId
    );

    List<ReminderLog> findByElderIdAndStatus(
            Long elderId,
            ReminderStatus status
    );

    boolean existsByMedicineIdAndScheduledTimeBetween(
            Long medicineId,
            LocalDateTime start,
            LocalDateTime end
    );

    List<ReminderLog> findByStatusAndScheduledTimeBefore(
            ReminderStatus status,
            LocalDateTime time
    );

    Optional<ReminderLog> findByMedicineIdAndScheduledTime(Long medicineId, LocalDateTime time);

    List<ReminderLog> findByElderIdInAndStatusOrderByScheduledTimeDesc(
            List<Long> elderIds,
            ReminderStatus status
    );

}
