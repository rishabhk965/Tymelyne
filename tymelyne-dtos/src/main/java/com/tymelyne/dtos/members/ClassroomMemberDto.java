package com.tymelyne.dtos.members;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ClassroomMember DTO extending Member
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClassroomMemberDto extends MemberDto {
    private String classroomId;
}
