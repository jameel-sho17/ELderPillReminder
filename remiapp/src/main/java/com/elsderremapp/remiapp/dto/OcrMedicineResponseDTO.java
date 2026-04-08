package com.elsderremapp.remiapp.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OcrMedicineResponseDTO {
    private String medicineName;
    private String dosage;
}

