package com.tymelyne.auth.service;

import com.tymelyne.beans.User;
import com.tymelyne.beans.auth.UserAuth;
import com.tymelyne.auth.dtos.AuthResponseDto;
import com.tymelyne.auth.dtos.UserLoginRequestDto;
import com.tymelyne.auth.dtos.UserResponseDto;
import com.tymelyne.auth.repository.UserAuthRepository;
import com.tymelyne.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Service for authentication operations
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final UserAuthRepository userAuthRepository;
    private final PasswordService passwordService;
    private final JwtService jwtService;
    private final UserService userService;

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_DURATION_MINUTES = 30;

    @Autowired
    public AuthService(UserRepository userRepository,
                      UserAuthRepository userAuthRepository,
                      PasswordService passwordService,
                      JwtService jwtService,
                      UserService userService) {
        this.userRepository = userRepository;
        this.userAuthRepository = userAuthRepository;
        this.passwordService = passwordService;
        this.jwtService = jwtService;
        this.userService = userService;
    }

    /**
     * Authenticate user and generate JWT token
     * @param loginDto the login request
     * @return authentication response with token
     * @throws IllegalArgumentException if authentication fails
     */
    @Transactional
    public AuthResponseDto login(UserLoginRequestDto loginDto) {
        // Find user by email
        Optional<User> userOpt = userRepository.findByEmailAndIsActive(
                loginDto.getEmail().toLowerCase().trim(), true);
        
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        User user = userOpt.get();

        // Find user auth
        Optional<UserAuth> userAuthOpt = userAuthRepository.findByUserId(user.getId());
        if (userAuthOpt.isEmpty()) {
            throw new IllegalArgumentException("Authentication data not found");
        }

        UserAuth userAuth = userAuthOpt.get();

        // Check if account is locked
        if (isAccountLocked(userAuth)) {
            throw new IllegalArgumentException("Account is temporarily locked due to multiple failed login attempts");
        }

        // Verify password
        if (!passwordService.verifyPassword(loginDto.getPassword(), userAuth.getPasswordHash())) {
            handleFailedLogin(userAuth);
            throw new IllegalArgumentException("Invalid email or password");
        }

        // Reset failed attempts on successful login
        resetFailedAttempts(userAuth);

        // Update last login time
        userService.updateLastLogin(user.getId());

        // Generate basic JWT token (without role)
        String token = jwtService.generateToken(user.getId(), user.getEmail());

        // Create user response
        UserResponseDto userResponse = UserResponseDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .phoneNumber(user.getPhoneNumber())
                .isActive(user.isActive())
                .createdAt(user.getCreatedAt())
                .lastLoginAt(LocalDateTime.now())
                .build();

        return AuthResponseDto.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(86400) // 24 hours
                .user(userResponse)
                .message("Login successful! Please select your role to continue.")
                .build();
    }

    /**
     * Validate JWT token
     * @param token the JWT token
     * @return true if valid, false otherwise
     */
    public boolean validateToken(String token) {
        try {
            String email = jwtService.extractUsername(token);
            Optional<User> userOpt = userRepository.findByEmailAndIsActive(email, true);
            return userOpt.isPresent() && jwtService.validateToken(token, email);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get user from JWT token
     * @param token the JWT token
     * @return Optional containing the user if found
     */
    public Optional<User> getUserFromToken(String token) {
        try {
            String email = jwtService.extractUsername(token);
            return userRepository.findByEmailAndIsActive(email, true);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    /**
     * Check if account is locked
     * @param userAuth the user auth entity
     * @return true if locked, false otherwise
     */
    private boolean isAccountLocked(UserAuth userAuth) {
        if (!userAuth.isLocked()) {
            return false;
        }

        // Check if lock has expired
        if (userAuth.getLockedUntil() != null && 
            LocalDateTime.now().isAfter(userAuth.getLockedUntil())) {
            // Unlock the account
            userAuth.setLocked(false);
            userAuth.setLockedUntil(null);
            userAuth.setFailedLoginAttempts(0);
            userAuthRepository.save(userAuth);
            return false;
        }

        return true;
    }

    /**
     * Handle failed login attempt
     * @param userAuth the user auth entity
     */
    private void handleFailedLogin(UserAuth userAuth) {
        userAuth.incrementFailedAttempts();

        if (userAuth.getFailedLoginAttempts() >= MAX_FAILED_ATTEMPTS) {
            userAuth.lockAccount(LOCK_DURATION_MINUTES);
        }

        userAuthRepository.save(userAuth);
    }

    /**
     * Reset failed login attempts
     * @param userAuth the user auth entity
     */
    private void resetFailedAttempts(UserAuth userAuth) {
        userAuth.resetFailedAttempts();
        userAuthRepository.save(userAuth);
    }
}
