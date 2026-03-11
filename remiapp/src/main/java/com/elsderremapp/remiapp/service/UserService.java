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
        public UserResponseDTO registerUser(UserRequestDTO request) {

            User user = User.builder()
                    .name(request.getName())
                    .email(request.getEmail())

                    // 🔐 ENCRYPT PASSWORD HERE
                    .password(passwordEncoder.encode(request.getPassword()))

                    .role(request.getRole())
                    .deviceToken(request.getDeviceToken())
                    .build();

            User savedUser = userRepository.save(user);

            return UserResponseDTO.builder()
                    .id(savedUser.getId())
                    .name(savedUser.getName())
                    .email(savedUser.getEmail())
                    .role(savedUser.getRole().name())
                    .deviceToken(savedUser.getDeviceToken())
                    .build();
        }

        public LoginResponse login(String email, String rawPassword) {

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Invalid email or password"));

            boolean isPasswordValid = passwordEncoder.matches(
                    rawPassword,
                    user.getPassword()
            );

            if (!isPasswordValid) {
                throw new ResourceNotFoundException("Invalid email or password");
            }

            String token = jwtService.generateToken(user);

            return LoginResponse.builder()
                    .token(token)
                    .role(user.getRole().name())
                    .build();
        }

        public UserResponseDTO getUserById(Long id) {

            User user = userRepository.findById(id)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("User not found with id " + id));

            return UserResponseDTO.builder()
                    .id(user.getId())
                    .name(user.getName())
                    .email(user.getEmail())
                    .role(user.getRole().name())
                    .deviceToken(user.getDeviceToken())
                    .build();
        }

    }
