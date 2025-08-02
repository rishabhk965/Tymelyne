package com.tymelyne.beans;

import com.tymelyne.beans.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Entity to track user role sessions and role-specific data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "user_role_sessions")
@CompoundIndex(def = "{'userId': 1, 'role': 1}", unique = true)
public class UserRoleSession {

    @Id
    private String id;

    @Indexed
    private String userId;

    private UserRole role;

    private boolean isCurrentSession;

    private LocalDateTime firstAccessedAt;

    private LocalDateTime lastAccessedAt;

    private int sessionCount;

    private long totalTimeSpentMinutes;

    // Role-specific data storage (flexible JSON-like structure)
    private Map<String, Object> roleData;

    // Progress tracking for role-specific activities
    private Map<String, Object> progressData;

    // Settings specific to this role
    private Map<String, Object> roleSettings;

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
        if (firstAccessedAt == null) {
            firstAccessedAt = now;
        }
        lastAccessedAt = now;
        if (sessionCount == 0) {
            sessionCount = 1;
        }
        if (totalTimeSpentMinutes == 0) {
            totalTimeSpentMinutes = 0;
        }
    }

    /**
     * Pre-update method to set update timestamp
     */
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
        lastAccessedAt = LocalDateTime.now();
    }

    /**
     * Start a new session for this role
     */
    public void startNewSession() {
        this.sessionCount++;
        this.lastAccessedAt = LocalDateTime.now();
        this.isCurrentSession = true;
    }

    /**
     * End the current session and calculate time spent
     */
    public void endSession() {
        if (isCurrentSession && lastAccessedAt != null) {
            // Calculate time spent in this session (simplified calculation)
            long minutesSpent = java.time.Duration.between(lastAccessedAt, LocalDateTime.now()).toMinutes();
            this.totalTimeSpentMinutes += Math.max(minutesSpent, 1); // At least 1 minute
        }
        this.isCurrentSession = false;
    }
}
