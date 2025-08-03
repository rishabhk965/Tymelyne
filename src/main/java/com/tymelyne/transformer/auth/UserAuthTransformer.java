package com.tymelyne.transformer.auth;

import com.tymelyne.beans.auth.UserAuth;
import com.tymelyne.dtos.auth.UserAuthDto;
import com.tymelyne.transformer.BaseTransformer;
import org.springframework.stereotype.Component;

/**
 * Transformer for converting between UserAuth entity and UserAuthDto
 */
@Component
public class UserAuthTransformer implements BaseTransformer<UserAuthDto, UserAuth> {

    @Override
    public UserAuth dtoToEntity(UserAuthDto dto) {
        if (dto == null) {
            return null;
        }
        
        UserAuth userAuth = new UserAuth();
        userAuth.setId(dto.getId());
        userAuth.setUserId(dto.getUserId());
        userAuth.setPasswordHash(dto.getPasswordHash());
        userAuth.setSalt(dto.getSalt());
        userAuth.setFailedLoginAttempts(dto.getFailedLoginAttempts());
        userAuth.setLastFailedLoginAt(dto.getLastFailedLoginAt());
        userAuth.setLocked(dto.isLocked());
        userAuth.setLockedUntil(dto.getLockedUntil());
        userAuth.setPasswordChangedAt(dto.getPasswordChangedAt());
        userAuth.setCreatedAt(dto.getCreatedAt());
        userAuth.setUpdatedAt(dto.getUpdatedAt());
        
        return userAuth;
    }

    @Override
    public UserAuthDto entityToDto(UserAuth entity) {
        if (entity == null) {
            return null;
        }
        
        UserAuthDto dto = new UserAuthDto();
        dto.setId(entity.getId());
        dto.setUserId(entity.getUserId());
        dto.setPasswordHash(entity.getPasswordHash());
        dto.setSalt(entity.getSalt());
        dto.setFailedLoginAttempts(entity.getFailedLoginAttempts());
        dto.setLastFailedLoginAt(entity.getLastFailedLoginAt());
        dto.setLocked(entity.isLocked());
        dto.setLockedUntil(entity.getLockedUntil());
        dto.setPasswordChangedAt(entity.getPasswordChangedAt());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        
        return dto;
    }
    
    /**
     * Transform UserAuthDto to UserAuth entity for creation (without ID)
     * @param dto the UserAuthDto
     * @return UserAuth entity ready for creation
     */
    public UserAuth dtoToEntityForCreation(UserAuthDto dto) {
        UserAuth userAuth = dtoToEntity(dto);
        if (userAuth != null) {
            userAuth.setId(null); // Let the database generate the ID
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            userAuth.setCreatedAt(now);
            userAuth.setUpdatedAt(now);
            userAuth.setPasswordChangedAt(now);
        }
        return userAuth;
    }
    
    /**
     * Transform UserAuthDto to UserAuth entity for update (preserves creation time)
     * @param dto the UserAuthDto
     * @param existingUserAuth the existing userAuth entity
     * @return UserAuth entity ready for update
     */
    public UserAuth dtoToEntityForUpdate(UserAuthDto dto, UserAuth existingUserAuth) {
        UserAuth userAuth = dtoToEntity(dto);
        if (userAuth != null && existingUserAuth != null) {
            userAuth.setCreatedAt(existingUserAuth.getCreatedAt()); // Preserve creation time
            userAuth.setUpdatedAt(java.time.LocalDateTime.now()); // Update modification time
        }
        return userAuth;
    }
    
    /**
     * Create a safe DTO without sensitive information (password hash, salt)
     * @param entity the UserAuth entity
     * @return UserAuthDto without sensitive data
     */
    public UserAuthDto entityToSafeDto(UserAuth entity) {
        UserAuthDto dto = entityToDto(entity);
        if (dto != null) {
            dto.setPasswordHash(null);
            dto.setSalt(null);
        }
        return dto;
    }
}
