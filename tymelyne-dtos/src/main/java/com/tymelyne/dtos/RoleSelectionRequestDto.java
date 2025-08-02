package com.tymelyne.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tymelyne.beans.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * DTO for role selection request
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleSelectionRequestDto {

    @JsonProperty("role")
    @NotNull(message = "Role is required")
    private UserRole role;
}
