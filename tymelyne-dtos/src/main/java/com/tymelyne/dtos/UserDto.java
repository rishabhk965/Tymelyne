package com.tymelyne.dtos;

import java.util.List;

import com.tymelyne.dtos.enums.UserRoleDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * User DTO representing a user in the Tymelyne system
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private String id;
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private boolean isActive;
    private long createdAt;
    private long updatedAt;
    private Long lastLoginAt;
    private List<String> memberIds;
    private UserRoleDto userRole;
}
