package com.crist.platform.authservice.service;

import com.crist.platform.authservice.audit.AuditService;
import com.crist.platform.authservice.dto.AuthResponse;
import com.crist.platform.authservice.dto.LoginRequest;
import com.crist.platform.authservice.dto.RegisterRequest;
import com.crist.platform.authservice.entity.Role;
import com.crist.platform.authservice.entity.User;
import com.crist.platform.authservice.exception.InvalidCredentialsException;
import com.crist.platform.authservice.exception.UserAlreadyExistsException;
import com.crist.platform.authservice.repository.UserRepository;
import com.crist.platform.authservice.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private AuthService authService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(UUID.randomUUID())
                .email("admin@test.com")
                .password("encoded-password")
                .role(Role.ADMIN)
                .createdAt(Instant.now())
                .build();
    }

    @Test
    void register_shouldCreateUser() {
        RegisterRequest request = new RegisterRequest("admin@test.com", "123456", Role.ADMIN);

        when(userRepository.findByEmail(request.email())).thenReturn(Optional.empty());
        when(passwordEncoder.encode("123456")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(jwtService.generateToken(any(User.class))).thenReturn("jwt-token");

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("jwt-token", response.token());
        assertEquals("admin@test.com", response.user().email());

        verify(userRepository).save(any(User.class));
        verify(auditService).log(
                eq("USER_REGISTERED"),
                eq(user.getId()),
                eq(user.getEmail()),
                eq(user.getRole().name()),
                eq("auth-service"),
                eq("user"),
                eq("SUCCESS"),
                eq("User registered successfully")
        );
    }

    @Test
    void register_shouldThrowWhenUserExists() {
        RegisterRequest request = new RegisterRequest("admin@test.com", "123456", Role.ADMIN);

        when(userRepository.findByEmail(request.email())).thenReturn(Optional.of(user));

        assertThrows(UserAlreadyExistsException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_shouldReturnToken() {
        LoginRequest request = new LoginRequest("admin@test.com", "123456");

        when(userRepository.findByEmail(request.email())).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("jwt-token");

        AuthResponse response = authService.login(request);

        assertEquals("jwt-token", response.token());
        assertEquals("admin@test.com", response.user().email());
    }

    @Test
    void login_shouldThrowWhenAuthenticationFails() {
        LoginRequest request = new LoginRequest("admin@test.com", "wrong");

        doThrow(new BadCredentialsException("Bad credentials"))
                .when(authenticationManager)
                .authenticate(any());

        assertThrows(InvalidCredentialsException.class, () -> authService.login(request));
    }
}