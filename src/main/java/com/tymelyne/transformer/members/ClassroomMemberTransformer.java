package com.tymelyne.transformer.members;

import com.tymelyne.beans.members.ClassroomMember;
import com.tymelyne.dtos.members.ClassroomMemberDto;
import com.tymelyne.transformer.BaseTransformer;
import org.springframework.stereotype.Component;

/**
 * Transformer for converting between ClassroomMember entity and ClassroomMemberDto
 */
@Component
public class ClassroomMemberTransformer implements BaseTransformer<ClassroomMemberDto, ClassroomMember> {

    @Override
    public ClassroomMember dtoToEntity(ClassroomMemberDto dto) {
        if (dto == null) {
            return null;
        }
        
        ClassroomMember classroomMember = new ClassroomMember();
        classroomMember.setClassroomId(dto.getClassroomId());
        
        // Set inherited Member fields
        classroomMember.setId(dto.getId());
        classroomMember.setUserId(dto.getUserId());
        classroomMember.setJoinedDate(dto.getJoinedDate());
        classroomMember.setInactive(dto.isInactive());
        
        // Set enum directly (using common enum from beans module)
        classroomMember.setRole(dto.getRole());
        
        return classroomMember;
    }

    @Override
    public ClassroomMemberDto entityToDto(ClassroomMember entity) {
        if (entity == null) {
            return null;
        }
        
        ClassroomMemberDto dto = new ClassroomMemberDto();
        dto.setClassroomId(entity.getClassroomId());
        
        // Set inherited Member fields
        dto.setId(entity.getId());
        dto.setUserId(entity.getUserId());
        dto.setJoinedDate(entity.getJoinedDate());
        dto.setInactive(entity.isInactive());
        
        // Set enum directly (using common enum from beans module)
        dto.setRole(entity.getRole());
        
        return dto;
    }
    
    /**
     * Transform ClassroomMemberDto to ClassroomMember entity for creation (without ID)
     * @param dto the ClassroomMemberDto
     * @return ClassroomMember entity ready for creation
     */
    public ClassroomMember dtoToEntityForCreation(ClassroomMemberDto dto) {
        ClassroomMember classroomMember = dtoToEntity(dto);
        if (classroomMember != null) {
            classroomMember.setId(null); // Let the database generate the ID
            if (classroomMember.getJoinedDate() == 0) {
                classroomMember.setJoinedDate(System.currentTimeMillis());
            }
            // Default to active member
            classroomMember.setInactive(false);
        }
        return classroomMember;
    }
    
    /**
     * Transform ClassroomMemberDto to ClassroomMember entity for update
     * @param dto the ClassroomMemberDto
     * @param existingMember the existing classroom member entity
     * @return ClassroomMember entity ready for update
     */
    public ClassroomMember dtoToEntityForUpdate(ClassroomMemberDto dto, ClassroomMember existingMember) {
        ClassroomMember classroomMember = dtoToEntity(dto);
        if (classroomMember != null && existingMember != null) {
            // Preserve joined date and classroom ID
            classroomMember.setJoinedDate(existingMember.getJoinedDate());
            classroomMember.setClassroomId(existingMember.getClassroomId());
        }
        return classroomMember;
    }
    
    /**
     * Update classroom member status (active/inactive)
     * @param entity the ClassroomMember entity
     * @param inactive the new inactive status
     * @return updated ClassroomMember entity
     */
    public ClassroomMember updateMemberStatus(ClassroomMember entity, boolean inactive) {
        if (entity != null) {
            entity.setInactive(inactive);
        }
        return entity;
    }
    
    /**
     * Update classroom member role
     * @param entity the ClassroomMember entity
     * @param role the new role
     * @return updated ClassroomMember entity
     */
    public ClassroomMember updateMemberRole(ClassroomMember entity, com.tymelyne.beans.enums.UserRole role) {
        if (entity != null && role != null) {
            entity.setRole(role);
        }
        return entity;
    }
    
    /**
     * Create a summary DTO with basic information only
     * @param entity the ClassroomMember entity
     * @return ClassroomMemberDto with summary information
     */
    public ClassroomMemberDto entityToSummaryDto(ClassroomMember entity) {
        if (entity == null) {
            return null;
        }
        
        ClassroomMemberDto dto = new ClassroomMemberDto();
        dto.setId(entity.getId());
        dto.setUserId(entity.getUserId());
        dto.setClassroomId(entity.getClassroomId());
        dto.setInactive(entity.isInactive());
        
        dto.setRole(entity.getRole());
        
        // Exclude joined date for summary
        
        return dto;
    }
}
