package com.tymelyne.dtos;

import com.tymelyne.dtos.enums.PermissionDto;
import com.tymelyne.dtos.enums.UserRoleDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.Set;

/**
 * DTO for role permission mapping
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolePermissionMappingDto {
    private Map<UserRoleDto, Set<PermissionDto>> rolePermissions;
}
