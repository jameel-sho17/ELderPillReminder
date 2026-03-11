package com.elsderremapp.remiapp.service;

import com.elsderremapp.remiapp.exception.BadRequestException;
import com.elsderremapp.remiapp.exception.ResourceNotFoundException;
import com.elsderremapp.remiapp.model.Role;
import com.elsderremapp.remiapp.model.User;
import com.elsderremapp.remiapp.repository.CaregiverLinkRepository;
import com.elsderremapp.remiapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RelationshipValidationService {
    private final UserRepository userRepository;
    private final CaregiverLinkRepository caregiverLinkRepository;

    public void validateAccessToElder(Long elderId) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User loggedInUser = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        User elder = userRepository.findById(elderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Elder not found"));

        // If logged-in user is ELDER
        if (loggedInUser.getRole() == Role.ELDER) {

            if (!loggedInUser.getId().equals(elderId)) {
                throw new BadRequestException("You can access only your own data");
            }

            return;
        }

        // If logged-in user is CAREGIVER
        if (loggedInUser.getRole() == Role.CAREGIVER) {

            caregiverLinkRepository
                    .findByElderAndCaregiver(elder, loggedInUser)
                    .orElseThrow(() ->
                            new BadRequestException("You are not linked to this elder"));

            return;
        }

        throw new BadRequestException("Unauthorized access");
    }
}
