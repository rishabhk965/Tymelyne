package com.tymelyne.dtos.members;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SchoolMember DTO extending Member
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SchoolMemberDto extends MemberDto {
    private String schoolId;
}
