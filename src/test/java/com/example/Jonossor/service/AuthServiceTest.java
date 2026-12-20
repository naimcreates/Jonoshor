package com.example.Jonossor.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.Jonossor.dto.RegisterRequest;
import com.example.Jonossor.exception.DuplicateEmailException;
import com.example.Jonossor.mapper.IssueMapper;
import com.example.Jonossor.model.User;
import com.example.Jonossor.model.enums.Role;
import com.example.Jonossor.repository.UserRepository;
import com.example.Jonossor.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtUtil jwtUtil;
    private AuthService authService;

    @BeforeEach
    void setUp() { authService = new AuthService(userRepository, passwordEncoder, authenticationManager, jwtUtil, new IssueMapper()); }

    @Test
    void duplicateEmailIsRejected() {
        RegisterRequest request = new RegisterRequest("নমুনা", "person@example.invalid", "password123");
        when(userRepository.existsByEmail("person@example.invalid")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registrationStoresEncodedPasswordAndAlwaysUsesCitizenRole() {
        RegisterRequest request = new RegisterRequest("নমুনা নাগরিক", "person@example.invalid", "password123");
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("bcrypt-hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtUtil.generateToken(any(User.class))).thenReturn("test-token");

        var response = authService.register(request);

        ArgumentCaptor<User> captured = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captured.capture());
        User saved = captured.getValue();
        assertEquals("bcrypt-hash", saved.getPassword());
        assertNotEquals(request.getPassword(), saved.getPassword());
        assertEquals(Role.CITIZEN, saved.getRole());
        assertEquals(Role.CITIZEN, response.getRole());
        assertEquals("test-token", response.getToken());
    }
}
