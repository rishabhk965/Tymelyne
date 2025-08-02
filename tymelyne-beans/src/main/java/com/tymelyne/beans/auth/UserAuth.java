package com.tymelyne.beans.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * UserAuth entity for storing authentication-related information separately from user profile
 * This follows the principle of separation of concerns and security best practices
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "user_auth")
public class UserAuth {

    @Id
    private String id;

    @Indexed(unique = true)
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

    /**
     * Pre-persist method to set creation timestamp
     */
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
        if (failedLoginAttempts == 0) {
            failedLoginAttempts = 0;
        }
        if (!isLocked) {
            isLocked = false;
        }
    }

    /**
     * Pre-update method to set update timestamp
     */
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Reset failed login attempts
     */
    public void resetFailedAttempts() {
        this.failedLoginAttempts = 0;
        this.lastFailedLoginAt = null;
        this.isLocked = false;
        this.lockedUntil = null;
    }

    /**
     * Increment failed login attempts
     */
    public void incrementFailedAttempts() {
        this.failedLoginAttempts++;
        this.lastFailedLoginAt = LocalDateTime.now();
    }

    /**
     * Lock the account for a specified duration
     */
    public void lockAccount(int lockDurationMinutes) {
        this.isLocked = true;
        this.lockedUntil = LocalDateTime.now().plusMinutes(lockDurationMinutes);
    }
}
