package com.elsderremapp.remiapp.controller;


import com.elsderremapp.remiapp.dto.UserRequestDTO;
import com.elsderremapp.remiapp.dto.UserResponseDTO;
import com.elsderremapp.remiapp.model.User;
import com.elsderremapp.remiapp.repository.MedicineRepository;
import com.elsderremapp.remiapp.repository.UserRepository;
import com.elsderremapp.remiapp.service.CurrentUserService;
import com.elsderremapp.remiapp.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor

public class UserController {
    private final UserService userService;
    private final CurrentUserService  currentUserService;
    private final UserRepository userRepository;
    private final MedicineRepository medicineRepository;

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> getCurrentUser() {
        User user = currentUserService.getCurrentUser();

        return ResponseEntity.ok(userService.getUserById(user.getId()));
    }
}
