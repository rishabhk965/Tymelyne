package com.tymelyne.dtos.members;

import com.tymelyne.beans.enums.UserRole;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Member DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MemberDto {
    private String id;
    private String userId;
    private UserRole role;
    private long joinedDate;
    private boolean inactive;
}
