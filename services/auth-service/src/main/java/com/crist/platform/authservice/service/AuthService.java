package com.crist.platform.authservice.service;

import com.crist.platform.authservice.audit.AuditService;
import com.crist.platform.authservice.dto.AuthResponse;
import com.crist.platform.authservice.dto.LoginRequest;
import com.crist.platform.authservice.dto.RegisterRequest;
import com.crist.platform.authservice.entity.User;
import com.crist.platform.authservice.exception.InvalidCredentialsException;
import com.crist.platform.authservice.exception.UserAlreadyExistsException;
import com.crist.platform.authservice.repository.UserRepository;
import com.crist.platform.authservice.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final AuditService auditService;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.email()).isPresent()) {
            auditService.log(
                    "USER_REGISTERED",
                    null,
                    request.email(),
                    request.role().name(),
                    "auth-service",
                    "user",
                    "FAILED",
                    "User already exists"
            );
            throw new UserAlreadyExistsException(request.email());
        }

        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(request.role())
                .build();

        User savedUser = userRepository.save(user);
        String token = jwtService.generateToken(savedUser);

        auditService.log(
                "USER_REGISTERED",
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getRole().name(),
                "auth-service",
                "user",
                "SUCCESS",
                "User registered successfully"
        );

        return new AuthResponse(
                token,
                new AuthResponse.UserResponse(
                        savedUser.getId(),
                        savedUser.getEmail(),
                        savedUser.getRole(),
                        savedUser.getCreatedAt()
                )
        );
    }

    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.email(),
                            request.password()
                    )
            );
        } catch (Exception ex) {
            auditService.log(
                    "USER_LOGIN",
                    null,
                    request.email(),
                    null,
                    "auth-service",
                    "user",
                    "FAILED",
                    "Invalid credentials"
            );
            throw new InvalidCredentialsException();
        }

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(InvalidCredentialsException::new);

        String token = jwtService.generateToken(user);

        auditService.log(
                "USER_LOGIN",
                user.getId(),
                user.getEmail(),
                user.getRole().name(),
                "auth-service",
                "user",
                "SUCCESS",
                "User logged in successfully"
        );

        return new AuthResponse(
                token,
                new AuthResponse.UserResponse(
                        user.getId(),
                        user.getEmail(),
                        user.getRole(),
                        user.getCreatedAt()
                )
        );
    }
}