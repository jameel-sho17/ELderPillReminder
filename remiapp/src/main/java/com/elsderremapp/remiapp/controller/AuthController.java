package com.elsderremapp.remiapp.controller;


import com.elsderremapp.remiapp.dto.LoginRequest;
import com.elsderremapp.remiapp.dto.LoginResponse;
import com.elsderremapp.remiapp.dto.UserRequestDTO;
import com.elsderremapp.remiapp.dto.UserResponseDTO;
import com.elsderremapp.remiapp.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    // 🔐 REGISTER
    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(
            @RequestBody UserRequestDTO request) {

        return ResponseEntity.ok(
                userService.registerUser(request)
        );
    }

    // 🔐 LOGIN
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
                userService.login(
                        request.getEmail(),
                        request.getPassword(),
                        request.getDeviceToken()
                )
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout() {

        // Clear authentication from current security context
        SecurityContextHolder.clearContext();

        return ResponseEntity.ok("Logged out successfully");
    }
}
