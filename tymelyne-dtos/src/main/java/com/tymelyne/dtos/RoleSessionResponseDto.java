package com.tymelyne.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tymelyne.beans.enums.Permission;
import com.tymelyne.beans.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * DTO for role session response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleSessionResponseDto {

    @JsonProperty("sessionId")
    private String sessionId;

    @JsonProperty("userId")
    private String userId;

    @JsonProperty("role")
    private UserRole role;

    @JsonProperty("permissions")
    private Set<Permission> permissions;

    @JsonProperty("capabilities")
    private Map<String, List<Permission>> capabilities;

    @JsonProperty("isNewRole")
    private boolean isNewRole;

    @JsonProperty("sessionCount")
    private int sessionCount;

    @JsonProperty("totalTimeSpentMinutes")
    private long totalTimeSpentMinutes;

    @JsonProperty("lastAccessedAt")
    private LocalDateTime lastAccessedAt;

    @JsonProperty("roleData")
    private Map<String, Object> roleData;

    @JsonProperty("progressData")
    private Map<String, Object> progressData;

    @JsonProperty("token")
    private String token;

    @JsonProperty("message")
    private String message;
}
