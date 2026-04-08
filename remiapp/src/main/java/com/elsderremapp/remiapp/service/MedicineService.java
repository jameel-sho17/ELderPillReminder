package com.elsderremapp.remiapp.service;

import com.elsderremapp.remiapp.dto.MedicineRequestDTO;
import com.elsderremapp.remiapp.dto.MedicineResponseDTO;
import com.elsderremapp.remiapp.exception.BadRequestException;
import com.elsderremapp.remiapp.exception.ResourceNotFoundException;
import com.elsderremapp.remiapp.model.Frequency;
import com.elsderremapp.remiapp.model.Medicine;
import com.elsderremapp.remiapp.model.User;
import com.elsderremapp.remiapp.repository.MedicineRepository;
import com.elsderremapp.remiapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicineService {

    private final MedicineRepository medicineRepository;
    private final UserRepository userRepository;

    // ================= ADD MEDICINE =================

    public MedicineResponseDTO addMedicine(
            MedicineRequestDTO request,
            User user) {

        LocalDate startDate = parseDate(request.getStartDate());

        LocalDate endDate = parseDate(request.getEndDate());

        validateDates(startDate, endDate);

        Frequency frequency = parseFrequency(request.getFrequency());

        Medicine medicine = Medicine.builder()
                .medicineName(request.getMedicineName())
                .dosage(request.getDosage())
                .time(parseTime(request.getTime()))
                .frequency(frequency)
                .confirmed(false)
                .user(user)
                .startDate(startDate)
                .endDate(endDate)
                .build();

        return mapToResponse(
                medicineRepository.save(medicine)
        );
    }


    // ================= GET MEDICINES =================

    public List<MedicineResponseDTO> getMedicines(Long userId) {

        return medicineRepository
                .findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    // ================= UPDATE MEDICINE =================

    public MedicineResponseDTO updateMedicine(
            Long id,
            MedicineRequestDTO request,
            User user) {

        Medicine medicine = medicineRepository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Medicine not found or access denied"
                        ));

        LocalDate startDate = parseDate(request.getStartDate());

        LocalDate endDate = parseDate(request.getEndDate());

        validateDates(startDate, endDate);

        medicine.setMedicineName(request.getMedicineName());

        medicine.setDosage(request.getDosage());

        medicine.setTime(parseTime(request.getTime()));

        medicine.setFrequency(parseFrequency(request.getFrequency()));

        medicine.setStartDate(startDate);

        medicine.setEndDate(endDate);

        return mapToResponse(
                medicineRepository.save(medicine)
        );
    }


    // ================= DELETE MEDICINE =================

    public void deleteMedicine(Long id, User user) {

        Medicine medicine = medicineRepository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Medicine not found or access denied"
                        ));

        medicineRepository.delete(medicine);
    }


    // ================= DATE PARSER =================

    private LocalDate parseDate(String date) {

        try {

            return LocalDate.parse(date);

        } catch (Exception e) {

            throw new BadRequestException(
                    "Invalid date format. Use YYYY-MM-DD"
            );
        }
    }


    // ================= TIME PARSER =================

    private LocalTime parseTime(String time) {

        try {

            return LocalTime.parse(time);

        } catch (Exception e) {

            throw new BadRequestException(
                    "Invalid time format. Use HH:mm"
            );
        }
    }


    // ================= DATE VALIDATION =================

    private void validateDates(
            LocalDate startDate,
            LocalDate endDate) {

        if (endDate.isBefore(startDate)) {

            throw new BadRequestException(
                    "End date cannot be before start date"
            );
        }
    }


    // ================= FREQUENCY PARSER =================

    private Frequency parseFrequency(String frequencyValue) {

        try {

            return Frequency.valueOf(
                    frequencyValue.toUpperCase()
            );

        } catch (Exception e) {

            throw new BadRequestException(
                    "Invalid frequency. Use DAILY, WEEKLY, MONTHLY"
            );
        }
    }


    // ================= RESPONSE MAPPER =================

    private MedicineResponseDTO mapToResponse(
            Medicine medicine) {

        return MedicineResponseDTO.builder()
                .id(medicine.getId())
                .medicineName(medicine.getMedicineName())
                .dosage(medicine.getDosage())
                .time(medicine.getTime().toString())
                .frequency(medicine.getFrequency().name())
                .confirmed(medicine.isConfirmed())
                .startDate(medicine.getStartDate().toString())
                .endDate(medicine.getEndDate().toString())
                .build();
    }

    //NEW
    private final OcrService ocrService;

    public MedicineResponseDTO uploadPrescriptionMedicine(

            MultipartFile file,
            String time,
            String frequencyValue,
            String startDateValue,
            String endDateValue,
            User user

    ) throws Exception {

        var extractedData = ocrService.extractMedicine(file);

        if (extractedData.getMedicineName().equals("Not detected")) {

            throw new BadRequestException(
                    "Medicine name could not be detected from image"
            );
        }


        LocalDate startDate = parseDate(startDateValue);

        LocalDate endDate = parseDate(endDateValue);

        validateDates(startDate, endDate);


        Medicine medicine = Medicine.builder()

                .medicineName(extractedData.getMedicineName())

                .dosage(extractedData.getDosage())

                .time(parseTime(time))

                .frequency(parseFrequency(frequencyValue))

                .confirmed(true)

                .user(user)

                .startDate(startDate)

                .endDate(endDate)

                .build();


        return mapToResponse(

                medicineRepository.save(medicine)

        );
    }

}
