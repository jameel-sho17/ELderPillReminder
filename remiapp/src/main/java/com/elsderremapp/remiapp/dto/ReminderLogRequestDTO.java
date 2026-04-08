package com.elsderremapp.remiapp.dto;

import lombok.Builder;
import lombok.Data;

@Data
public class ReminderLogRequestDTO {
    private Long medicineId;
    private String scheduledTime;
}
