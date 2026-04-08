package com.elsderremapp.remiapp.service;

import com.elsderremapp.remiapp.dto.LoginResponse;
import com.elsderremapp.remiapp.dto.UserRequestDTO;
import com.elsderremapp.remiapp.dto.UserResponseDTO;
import com.elsderremapp.remiapp.exception.ResourceNotFoundException;
import com.elsderremapp.remiapp.model.Role;
import com.elsderremapp.remiapp.model.User;
import com.elsderremapp.remiapp.repository.UserRepository;
import com.elsderremapp.remiapp.security.JwtService;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

    @Service
    @RequiredArgsConstructor
    public class UserService {
        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtService jwtService;

        // ================= REGISTER USER =================

        public UserResponseDTO registerUser(UserRequestDTO request) {

            // ✅ prevent duplicate email registration
            if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new RuntimeException("Email already registered");
            }

            User user = User.builder()
                    .name(request.getName())
                    .email(request.getEmail())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .role(request.getRole())
                    .deviceToken(request.getDeviceToken()) // Firebase token stored
                    .build();

            User savedUser = userRepository.save(user);

            return mapToResponse(savedUser);
        }


        // ================= LOGIN USER =================

        public LoginResponse login(
                String email,
                String rawPassword,
                String deviceToken // 🔥 Firebase token from mobile app
        ) {

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Invalid email or password"
                            ));

            boolean isPasswordValid = passwordEncoder.matches(
                    rawPassword,
                    user.getPassword()
            );

            if (!isPasswordValid) {
                throw new ResourceNotFoundException(
                        "Invalid email or password"
                );
            }

            // ✅ Update Firebase device token every login
            if (deviceToken != null && !deviceToken.isBlank()) {

                user.setDeviceToken(deviceToken);

                userRepository.save(user);
            }

            String token = jwtService.generateToken(user);

            return LoginResponse.builder()
                    .token(token)
                    .role(user.getRole().name())
                    .userId(user.getId()) // helpful for frontend usage
                    .build();
        }


        // ================= GET USER BY ID =================

        public UserResponseDTO getUserById(Long id) {

            User user = userRepository.findById(id)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "User not found with id " + id
                            ));

            return mapToResponse(user);
        }


        // ================= RESPONSE MAPPER =================

        private UserResponseDTO mapToResponse(User user) {

            return UserResponseDTO.builder()
                    .id(user.getId())
                    .name(user.getName())
                    .email(user.getEmail())
                    .role(user.getRole().name())
                    .build();
        }
    }
