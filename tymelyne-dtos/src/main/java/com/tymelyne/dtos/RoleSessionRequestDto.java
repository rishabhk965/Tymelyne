package com.tymelyne.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tymelyne.beans.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * DTO for role session selection request
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleSessionRequestDto {

    @JsonProperty("role")
    @NotNull(message = "Role is required")
    private UserRole role;
}
