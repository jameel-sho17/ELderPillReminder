package com.elsderremapp.remiapp.controller;

import com.elsderremapp.remiapp.service.RelationshipValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/elder")
@RequiredArgsConstructor
public class ElderController {
    private final RelationshipValidationService relationshipValidationService;
    //only authenticated ELDER or CAREGIVER can attempt
    @PreAuthorize("hasAnyRole('ELDER','CAREGIVER')")
    @GetMapping("/{elderId}/profile")
    public ResponseEntity<String> getElderProfile(@PathVariable Long elderId) {

        // 🔐 Relationship-level validation
        relationshipValidationService.validateAccessToElder(elderId);

        return ResponseEntity.ok("Elder profile data accessed securely");
    }
}
