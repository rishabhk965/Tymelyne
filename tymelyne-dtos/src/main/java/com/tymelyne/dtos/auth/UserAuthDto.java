package com.tymelyne.dtos.auth;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * UserAuth DTO for storing authentication-related information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAuthDto {

    private String id;
    private String userId;
    private String passwordHash;
    private String salt;
    private int failedLoginAttempts;
    private LocalDateTime lastFailedLoginAt;
    private boolean isLocked;
    private LocalDateTime lockedUntil;
    private LocalDateTime passwordChangedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
