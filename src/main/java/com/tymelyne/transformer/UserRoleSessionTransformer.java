package com.tymelyne.transformer;

import com.tymelyne.beans.UserRoleSession;
import com.tymelyne.dtos.UserRoleSessionDto;
import org.springframework.stereotype.Component;

/**
 * Transformer for converting between UserRoleSession entity and UserRoleSessionDto
 */
@Component
public class UserRoleSessionTransformer implements BaseTransformer<UserRoleSessionDto, UserRoleSession> {

    @Override
    public UserRoleSession dtoToEntity(UserRoleSessionDto dto) {
        if (dto == null) {
            return null;
        }
        
        UserRoleSession session = new UserRoleSession();
        session.setId(dto.getId());
        session.setUserId(dto.getUserId());
        session.setCurrentSession(dto.isCurrentSession());
        session.setFirstAccessedAt(dto.getFirstAccessedAt());
        session.setLastAccessedAt(dto.getLastAccessedAt());
        session.setSessionCount(dto.getSessionCount());
        session.setTotalTimeSpentMinutes(dto.getTotalTimeSpentMinutes());
        session.setRoleData(dto.getRoleData());
        session.setProgressData(dto.getProgressData());
        session.setRoleSettings(dto.getRoleSettings());
        session.setCreatedAt(dto.getCreatedAt());
        session.setUpdatedAt(dto.getUpdatedAt());
        
        // Set enum directly (using common enum from beans module)
        session.setRole(dto.getRole());
        
        return session;
    }

    @Override
    public UserRoleSessionDto entityToDto(UserRoleSession entity) {
        if (entity == null) {
            return null;
        }
        
        UserRoleSessionDto dto = new UserRoleSessionDto();
        dto.setId(entity.getId());
        dto.setUserId(entity.getUserId());
        dto.setCurrentSession(entity.isCurrentSession());
        dto.setFirstAccessedAt(entity.getFirstAccessedAt());
        dto.setLastAccessedAt(entity.getLastAccessedAt());
        dto.setSessionCount(entity.getSessionCount());
        dto.setTotalTimeSpentMinutes(entity.getTotalTimeSpentMinutes());
        dto.setRoleData(entity.getRoleData());
        dto.setProgressData(entity.getProgressData());
        dto.setRoleSettings(entity.getRoleSettings());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        
        // Set enum directly (using common enum from beans module)
        dto.setRole(entity.getRole());
        
        return dto;
    }
    
    /**
     * Transform UserRoleSessionDto to UserRoleSession entity for creation (without ID)
     * @param dto the UserRoleSessionDto
     * @return UserRoleSession entity ready for creation
     */
    public UserRoleSession dtoToEntityForCreation(UserRoleSessionDto dto) {
        UserRoleSession session = dtoToEntity(dto);
        if (session != null) {
            session.setId(null); // Let the database generate the ID
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            session.setFirstAccessedAt(now);
            session.setLastAccessedAt(now);
            session.setCreatedAt(now);
            session.setUpdatedAt(now);
            session.setSessionCount(1); // First session
            session.setTotalTimeSpentMinutes(0L); // Initialize time spent
            session.setCurrentSession(true); // New session is current
        }
        return session;
    }
    
    /**
     * Transform UserRoleSessionDto to UserRoleSession entity for update
     * @param dto the UserRoleSessionDto
     * @param existingSession the existing session entity
     * @return UserRoleSession entity ready for update
     */
    public UserRoleSession dtoToEntityForUpdate(UserRoleSessionDto dto, UserRoleSession existingSession) {
        UserRoleSession session = dtoToEntity(dto);
        if (session != null && existingSession != null) {
            // Preserve creation time and first access time
            session.setCreatedAt(existingSession.getCreatedAt());
            session.setFirstAccessedAt(existingSession.getFirstAccessedAt());
            session.setUpdatedAt(java.time.LocalDateTime.now());
        }
        return session;
    }
    
    /**
     * Update session access time and increment session count
     * @param entity the UserRoleSession entity
     * @return updated UserRoleSession entity
     */
    public UserRoleSession updateSessionAccess(UserRoleSession entity) {
        if (entity != null) {
            entity.setLastAccessedAt(java.time.LocalDateTime.now());
            entity.setSessionCount(entity.getSessionCount() + 1);
            entity.setUpdatedAt(java.time.LocalDateTime.now());
        }
        return entity;
    }
    
    /**
     * Update session time spent
     * @param entity the UserRoleSession entity
     * @param additionalMinutes additional minutes to add
     * @return updated UserRoleSession entity
     */
    public UserRoleSession updateTimeSpent(UserRoleSession entity, long additionalMinutes) {
        if (entity != null) {
            entity.setTotalTimeSpentMinutes(entity.getTotalTimeSpentMinutes() + additionalMinutes);
            entity.setLastAccessedAt(java.time.LocalDateTime.now());
            entity.setUpdatedAt(java.time.LocalDateTime.now());
        }
        return entity;
    }
    
    /**
     * Set session as current and deactivate others
     * @param entity the UserRoleSession entity
     * @return updated UserRoleSession entity
     */
    public UserRoleSession setAsCurrentSession(UserRoleSession entity) {
        if (entity != null) {
            entity.setCurrentSession(true);
            entity.setLastAccessedAt(java.time.LocalDateTime.now());
            entity.setUpdatedAt(java.time.LocalDateTime.now());
        }
        return entity;
    }
    
    /**
     * Create a summary DTO with basic information only
     * @param entity the UserRoleSession entity
     * @return UserRoleSessionDto with summary information
     */
    public UserRoleSessionDto entityToSummaryDto(UserRoleSession entity) {
        if (entity == null) {
            return null;
        }
        
        UserRoleSessionDto dto = new UserRoleSessionDto();
        dto.setId(entity.getId());
        dto.setUserId(entity.getUserId());
        dto.setCurrentSession(entity.isCurrentSession());
        dto.setLastAccessedAt(entity.getLastAccessedAt());
        dto.setTotalTimeSpentMinutes(entity.getTotalTimeSpentMinutes());
        
        dto.setRole(entity.getRole());
        
        // Exclude detailed data for summary
        
        return dto;
    }
}
