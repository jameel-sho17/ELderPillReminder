package com.elsderremapp.remiapp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/caregiver")
@RequiredArgsConstructor
public class CaregiverController {

    @PreAuthorize("hasRole('CAREGIVER')")
    @GetMapping("/dashboard")
    public ResponseEntity<String> caregiverDashboard() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return ResponseEntity.ok(
                "Caregiver dashboard accessed securely by: " + email
        );
    }
}
