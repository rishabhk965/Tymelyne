package com.tymelyne.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tymelyne.beans.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for user role history
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRoleHistoryDto {

    @JsonProperty("role")
    private UserRole role;

    @JsonProperty("sessionCount")
    private int sessionCount;

    @JsonProperty("totalTimeSpentMinutes")
    private long totalTimeSpentMinutes;

    @JsonProperty("firstAccessedAt")
    private LocalDateTime firstAccessedAt;

    @JsonProperty("lastAccessedAt")
    private LocalDateTime lastAccessedAt;

    @JsonProperty("hasData")
    private boolean hasData;
}
