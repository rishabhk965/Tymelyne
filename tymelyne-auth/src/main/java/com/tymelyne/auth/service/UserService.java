package com.tymelyne.auth.service;

import com.tymelyne.beans.User;
import com.tymelyne.beans.auth.UserAuth;
import com.tymelyne.auth.dtos.UserRegistrationRequestDto;
import com.tymelyne.auth.dtos.UserResponseDto;
import com.tymelyne.auth.repository.UserRepository;
import com.tymelyne.auth.repository.UserAuthRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Service for user operations
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserAuthRepository userAuthRepository;
    private final PasswordService passwordService;

    @Autowired
    public UserService(UserRepository userRepository, 
                      UserAuthRepository userAuthRepository,
                      PasswordService passwordService) {
        this.userRepository = userRepository;
        this.userAuthRepository = userAuthRepository;
        this.passwordService = passwordService;
    }

    /**
     * Register a new user
     * @param registrationDto the registration request
     * @return the created user response
     * @throws IllegalArgumentException if validation fails
     */
    @Transactional
    public UserResponseDto registerUser(UserRegistrationRequestDto registrationDto) {
        // Validate input
        validateRegistrationRequest(registrationDto);

        // Check if user already exists
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new IllegalArgumentException("User with this email already exists");
        }

        // Create user entity
        User user = User.builder()
                .email(registrationDto.getEmail().toLowerCase().trim())
                .name(registrationDto.getName().trim())
                .phoneNumber(registrationDto.getPhoneNumber().trim())
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Save user
        User savedUser = userRepository.save(user);

        // Create user auth
        UserAuth userAuth = UserAuth.builder()
                .userId(savedUser.getId())
                .passwordHash(passwordService.hashPassword(registrationDto.getPassword()))
                .salt(passwordService.generateSalt())
                .failedLoginAttempts(0)
                .isLocked(false)
                .passwordChangedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        userAuthRepository.save(userAuth);

        return convertToResponseDto(savedUser);
    }

    /**
     * Find user by email
     * @param email the email to search for
     * @return Optional containing the user if found
     */
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email.toLowerCase().trim());
    }

    /**
     * Find user by ID
     * @param userId the user ID
     * @return Optional containing the user if found
     */
    public Optional<User> findById(String userId) {
        return userRepository.findById(userId);
    }

    /**
     * Update user's last login time
     * @param userId the user ID
     */
    @Transactional
    public void updateLastLogin(String userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setLastLoginAt(LocalDateTime.now());
            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);
        }
    }

    /**
     * Convert User entity to UserResponseDto
     * @param user the user entity
     * @return user response DTO
     */
    private UserResponseDto convertToResponseDto(User user) {
        return UserResponseDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .phoneNumber(user.getPhoneNumber())
                .isActive(user.isActive())
                .createdAt(user.getCreatedAt())
                .lastLoginAt(user.getLastLoginAt())
                .build();
    }

    /**
     * Validate registration request
     * @param registrationDto the registration request
     * @throws IllegalArgumentException if validation fails
     */
    private void validateRegistrationRequest(UserRegistrationRequestDto registrationDto) {
        if (!registrationDto.getPassword().equals(registrationDto.getConfirmPassword())) {
            throw new IllegalArgumentException("Password and confirm password do not match");
        }

        if (!passwordService.isPasswordStrong(registrationDto.getPassword())) {
            throw new IllegalArgumentException("Password does not meet strength requirements");
        }
    }
}
