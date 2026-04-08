package com.elsderremapp.remiapp.controller;

import com.elsderremapp.remiapp.dto.CaregiverLinkRequestDTO;
import com.elsderremapp.remiapp.dto.CaregiverLinkResponseDTO;
import com.elsderremapp.remiapp.model.User;
import com.elsderremapp.remiapp.service.CaregiverLinkService;
import com.elsderremapp.remiapp.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/caregiver-links")
@RequiredArgsConstructor
public class CaregiverLinkController {

    private final CaregiverLinkService caregiverLinkService;
    private final CurrentUserService currentUserService;

    @GetMapping("/my-caregivers")
    public ResponseEntity<List<CaregiverLinkResponseDTO>>
    getCaregiversForElder() {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.ok(
                caregiverLinkService.getCaregiversForElder(user.getId())
        );
    }

    @GetMapping("/my-elders")
    public ResponseEntity<List<CaregiverLinkResponseDTO>>
    getEldersForCaregiver() {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.ok(
                caregiverLinkService.getEldersForCaregiver(user.getId())
        );
    }
    @DeleteMapping("/disconnect")
    public ResponseEntity<String> disconnect(
            @RequestParam Long elderId,
            @RequestParam Long caregiverId) {

        caregiverLinkService.disconnectCaregiver(elderId, caregiverId);
        return ResponseEntity.ok("Caregiver disconnected successfully");
    }

}
