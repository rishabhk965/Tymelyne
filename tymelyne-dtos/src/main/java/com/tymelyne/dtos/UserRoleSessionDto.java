package com.tymelyne.dtos;

import com.tymelyne.beans.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO to track user role sessions and role-specific data
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRoleSessionDto {

    private String id;
    private String userId;
    private UserRole role;
    private boolean isCurrentSession;
    private LocalDateTime firstAccessedAt;
    private LocalDateTime lastAccessedAt;
    private int sessionCount;
    private long totalTimeSpentMinutes;
    private Map<String, Object> roleData;
    private Map<String, Object> progressData;
    private Map<String, Object> roleSettings;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
