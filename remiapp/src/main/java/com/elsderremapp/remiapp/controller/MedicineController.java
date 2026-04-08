package com.elsderremapp.remiapp.controller;

import com.elsderremapp.remiapp.dto.MedicineRequestDTO;
import com.elsderremapp.remiapp.dto.MedicineResponseDTO;
import com.elsderremapp.remiapp.model.User;
import com.elsderremapp.remiapp.service.CurrentUserService;
import com.elsderremapp.remiapp.service.MedicineService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


import java.util.List;
@RestController
@RequestMapping("/api/medicines")
@RequiredArgsConstructor
@CrossOrigin
public class MedicineController {
    private  final MedicineService medicineService;
    private final CurrentUserService currentUserService;

    // ================= ADD MEDICINE =================

    @PostMapping
    public ResponseEntity<MedicineResponseDTO> addMedicine(
            @RequestBody MedicineRequestDTO request) {

        User currentUser = currentUserService.getCurrentUser();

        return ResponseEntity.ok(
                medicineService.addMedicine(request, currentUser)
        );
    }


    // ================= GET MY MEDICINES =================

    @GetMapping("/my")
    public ResponseEntity<List<MedicineResponseDTO>> getMedicines() {

        User currentUser = currentUserService.getCurrentUser();

        return ResponseEntity.ok(
                medicineService.getMedicines(currentUser.getId())
        );
    }


    // ================= UPDATE MEDICINE =================

    @PutMapping("/{id}")
    public ResponseEntity<MedicineResponseDTO> updateMedicine(
            @PathVariable Long id,
            @RequestBody MedicineRequestDTO request) {

        User currentUser = currentUserService.getCurrentUser();

        return ResponseEntity.ok(
                medicineService.updateMedicine(id, request, currentUser)
        );
    }


    // ================= DELETE MEDICINE =================

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMedicine(
            @PathVariable Long id) {

        User currentUser = currentUserService.getCurrentUser();

        medicineService.deleteMedicine(id, currentUser);

        return ResponseEntity.ok("Medicine deleted successfully");
    }



    //NEW ONE
    @PostMapping(
            value = "/upload-prescription",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<MedicineResponseDTO> uploadPrescription(

            @RequestParam MultipartFile file,

            @RequestParam String time,

            @RequestParam String frequency,

            @RequestParam String startDate,

            @RequestParam String endDate

    ) throws Exception {

        User currentUser = currentUserService.getCurrentUser();

        return ResponseEntity.ok(

                medicineService.uploadPrescriptionMedicine(
                        file,
                        time,
                        frequency,
                        startDate,
                        endDate,
                        currentUser
                )
        );
    }


}
