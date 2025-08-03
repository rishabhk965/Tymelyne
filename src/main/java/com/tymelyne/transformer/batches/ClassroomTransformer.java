package com.tymelyne.transformer.batches;

import com.tymelyne.beans.batches.Classroom;
import com.tymelyne.dtos.batches.ClassroomDto;
import com.tymelyne.transformer.BaseTransformer;
import org.springframework.stereotype.Component;

/**
 * Transformer for converting between Classroom entity and ClassroomDto
 */
@Component
public class ClassroomTransformer implements BaseTransformer<ClassroomDto, Classroom> {

    @Override
    public Classroom dtoToEntity(ClassroomDto dto) {
        if (dto == null) {
            return null;
        }
        
        Classroom classroom = new Classroom();
        classroom.setId(dto.getId());
        classroom.setGrade(dto.getGrade());
        classroom.setSection(dto.getSection());
        classroom.setSchoolId(dto.getSchoolId());
        classroom.setClassroomMemberIds(dto.getClassroomMemberIds());
        classroom.setStudentsCount(dto.getStudentsCount());
        classroom.setCreatorId(dto.getCreatorId());
        
        return classroom;
    }

    @Override
    public ClassroomDto entityToDto(Classroom entity) {
        if (entity == null) {
            return null;
        }
        
        ClassroomDto dto = new ClassroomDto();
        dto.setId(entity.getId());
        dto.setGrade(entity.getGrade());
        dto.setSection(entity.getSection());
        dto.setSchoolId(entity.getSchoolId());
        dto.setClassroomMemberIds(entity.getClassroomMemberIds());
        dto.setStudentsCount(entity.getStudentsCount());
        dto.setCreatorId(entity.getCreatorId());
        
        return dto;
    }
    
    /**
     * Transform ClassroomDto to Classroom entity for creation (without ID)
     * @param dto the ClassroomDto
     * @return Classroom entity ready for creation
     */
    public Classroom dtoToEntityForCreation(ClassroomDto dto) {
        Classroom classroom = dtoToEntity(dto);
        if (classroom != null) {
            classroom.setId(null); // Let the database generate the ID
            if (classroom.getStudentsCount() == null) {
                classroom.setStudentsCount(0L); // Initialize students count
            }
        }
        return classroom;
    }
    
    /**
     * Transform ClassroomDto to Classroom entity for update
     * @param dto the ClassroomDto
     * @return Classroom entity ready for update
     */
    public Classroom dtoToEntityForUpdate(ClassroomDto dto) {
        return dtoToEntity(dto);
    }
    
    /**
     * Create a summary DTO with basic information only
     * @param entity the Classroom entity
     * @return ClassroomDto with summary information
     */
    public ClassroomDto entityToSummaryDto(Classroom entity) {
        if (entity == null) {
            return null;
        }
        
        ClassroomDto dto = new ClassroomDto();
        dto.setId(entity.getId());
        dto.setGrade(entity.getGrade());
        dto.setSection(entity.getSection());
        dto.setSchoolId(entity.getSchoolId());
        dto.setStudentsCount(entity.getStudentsCount());
        dto.setCreatorId(entity.getCreatorId());
        // Exclude member IDs for summary
        
        return dto;
    }
    
    /**
     * Update entity with DTO data while preserving certain fields
     * @param entity the existing Classroom entity
     * @param dto the ClassroomDto with updates
     * @return updated Classroom entity
     */
    public Classroom updateEntityFromDto(Classroom entity, ClassroomDto dto) {
        if (entity == null || dto == null) {
            return entity;
        }
        
        // Update only modifiable fields
        if (dto.getGrade() != null) {
            entity.setGrade(dto.getGrade());
        }
        if (dto.getSection() != null) {
            entity.setSection(dto.getSection());
        }
        if (dto.getStudentsCount() != null) {
            entity.setStudentsCount(dto.getStudentsCount());
        }
        if (dto.getClassroomMemberIds() != null) {
            entity.setClassroomMemberIds(dto.getClassroomMemberIds());
        }
        
        return entity;
    }
}
