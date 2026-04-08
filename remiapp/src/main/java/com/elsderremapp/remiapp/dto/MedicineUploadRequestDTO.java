package com.elsderremapp.remiapp.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;


@Data
public class MedicineUploadRequestDTO {
    private MultipartFile file;

    private String time;

    private String frequency;

    private String startDate;

    private String endDate;
}
