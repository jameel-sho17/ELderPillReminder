package com.elsderremapp.remiapp.controller;

import com.elsderremapp.remiapp.dto.HealthDataRequestDTO;
import com.elsderremapp.remiapp.dto.HealthDataResponseDTO;
import com.elsderremapp.remiapp.model.HealthData;
import com.elsderremapp.remiapp.model.User;
import com.elsderremapp.remiapp.service.CurrentUserService;
import com.elsderremapp.remiapp.service.HealthDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/health-data")
@RequiredArgsConstructor
public class HealthDataController {
    private final HealthDataService healthDataService;
    private final CurrentUserService currentUserService;
    @PostMapping
    public HealthDataResponseDTO createHealthData(
            @RequestBody HealthDataRequestDTO request) {

        User user = currentUserService.getCurrentUser();
        return healthDataService.createHealthData(user.getId(), request);
    }

    @GetMapping("/my")
    public List<HealthDataResponseDTO> getHealthHistory() {


        User user = currentUserService.getCurrentUser();
        return healthDataService.getHealthHistory(user.getId());
    }
}
