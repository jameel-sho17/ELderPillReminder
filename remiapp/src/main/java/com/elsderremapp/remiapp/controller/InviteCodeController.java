package com.elsderremapp.remiapp.controller;

import com.elsderremapp.remiapp.dto.CaregiverLinkResponseDTO;
import com.elsderremapp.remiapp.dto.ConnectUsingCodeRequestDTO;
import com.elsderremapp.remiapp.dto.GenerateInviteRequestDTO;
import com.elsderremapp.remiapp.dto.InviteCodeResponseDTO;
import com.elsderremapp.remiapp.service.InviteCodeService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/invite-code")
@RequiredArgsConstructor
public class InviteCodeController {
    private final InviteCodeService inviteCodeService;
    // Only ELDER can generate code
    @PreAuthorize("hasRole('ELDER')")
    @PostMapping("/generate")
    public ResponseEntity<InviteCodeResponseDTO> generateCode() {

        return ResponseEntity.ok(
                inviteCodeService.generateInviteCode()
        );
    }

    // Only CAREGIVER can connect
    @PreAuthorize("hasRole('CAREGIVER')")
    @PostMapping("/connect")
    public ResponseEntity<CaregiverLinkResponseDTO> connectUsingCode(
            @RequestBody ConnectUsingCodeRequestDTO dto) {

        return ResponseEntity.ok(
                inviteCodeService.connectUsingCode(dto)
        );
    }
}
