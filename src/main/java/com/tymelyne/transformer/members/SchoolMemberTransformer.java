package com.tymelyne.transformer.members;

import com.tymelyne.beans.members.SchoolMember;
import com.tymelyne.dtos.members.SchoolMemberDto;
import com.tymelyne.transformer.BaseTransformer;
import org.springframework.stereotype.Component;

/**
 * Transformer for converting between SchoolMember entity and SchoolMemberDto
 */
@Component
public class SchoolMemberTransformer implements BaseTransformer<SchoolMemberDto, SchoolMember> {

    @Override
    public SchoolMember dtoToEntity(SchoolMemberDto dto) {
        if (dto == null) {
            return null;
        }
        
        SchoolMember schoolMember = new SchoolMember();
        schoolMember.setSchoolId(dto.getSchoolId());
        
        // Set inherited Member fields
        schoolMember.setId(dto.getId());
        schoolMember.setUserId(dto.getUserId());
        schoolMember.setJoinedDate(dto.getJoinedDate());
        schoolMember.setInactive(dto.isInactive());
        
        // Set enum directly (using common enum from beans module)
        schoolMember.setRole(dto.getRole());
        
        return schoolMember;
    }

    @Override
    public SchoolMemberDto entityToDto(SchoolMember entity) {
        if (entity == null) {
            return null;
        }
        
        SchoolMemberDto dto = new SchoolMemberDto();
        dto.setSchoolId(entity.getSchoolId());
        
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
     * Transform SchoolMemberDto to SchoolMember entity for creation (without ID)
     * @param dto the SchoolMemberDto
     * @return SchoolMember entity ready for creation
     */
    public SchoolMember dtoToEntityForCreation(SchoolMemberDto dto) {
        SchoolMember schoolMember = dtoToEntity(dto);
        if (schoolMember != null) {
            schoolMember.setId(null); // Let the database generate the ID
            if (schoolMember.getJoinedDate() == 0) {
                schoolMember.setJoinedDate(System.currentTimeMillis());
            }
            // Default to active member
            schoolMember.setInactive(false);
        }
        return schoolMember;
    }
    
    /**
     * Transform SchoolMemberDto to SchoolMember entity for update
     * @param dto the SchoolMemberDto
     * @param existingMember the existing school member entity
     * @return SchoolMember entity ready for update
     */
    public SchoolMember dtoToEntityForUpdate(SchoolMemberDto dto, SchoolMember existingMember) {
        SchoolMember schoolMember = dtoToEntity(dto);
        if (schoolMember != null && existingMember != null) {
            // Preserve joined date and school ID
            schoolMember.setJoinedDate(existingMember.getJoinedDate());
            schoolMember.setSchoolId(existingMember.getSchoolId());
        }
        return schoolMember;
    }
    
    /**
     * Update school member status (active/inactive)
     * @param entity the SchoolMember entity
     * @param inactive the new inactive status
     * @return updated SchoolMember entity
     */
    public SchoolMember updateMemberStatus(SchoolMember entity, boolean inactive) {
        if (entity != null) {
            entity.setInactive(inactive);
        }
        return entity;
    }
    
    /**
     * Update school member role
     * @param entity the SchoolMember entity
     * @param role the new role
     * @return updated SchoolMember entity
     */
    public SchoolMember updateMemberRole(SchoolMember entity, com.tymelyne.beans.enums.UserRole role) {
        if (entity != null && role != null) {
            entity.setRole(role);
        }
        return entity;
    }
    
    /**
     * Create a summary DTO with basic information only
     * @param entity the SchoolMember entity
     * @return SchoolMemberDto with summary information
     */
    public SchoolMemberDto entityToSummaryDto(SchoolMember entity) {
        if (entity == null) {
            return null;
        }
        
        SchoolMemberDto dto = new SchoolMemberDto();
        dto.setId(entity.getId());
        dto.setUserId(entity.getUserId());
        dto.setSchoolId(entity.getSchoolId());
        dto.setInactive(entity.isInactive());
        
        dto.setRole(entity.getRole());
        
        // Exclude joined date for summary
        
        return dto;
    }
}
