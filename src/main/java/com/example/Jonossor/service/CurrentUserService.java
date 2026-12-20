package com.example.Jonossor.service;

import com.example.Jonossor.exception.ResourceNotFoundException;
import com.example.Jonossor.model.User;
import com.example.Jonossor.repository.UserRepository;
import java.util.Locale;
import org.springframework.stereotype.Service;

// Shared helper for Phase 2+ services: resolve the authenticated user entity
// from the JWT subject (email). Phase 1 services keep their own private
// copies so their behaviour is untouched.
@Service
public class CurrentUserService {
    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User require(String email) {
        if (email == null || email.isBlank()) {
            throw new ResourceNotFoundException("Account not found.");
        }
        return userRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ResourceNotFoundException("Account not found."));
    }

    public User optional(String email) {
        if (email == null || email.isBlank()) return null;
        return userRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT)).orElse(null);
    }
}
