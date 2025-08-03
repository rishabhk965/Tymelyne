package com.tymelyne.transformer;

import com.tymelyne.beans.User;
import com.tymelyne.beans.enums.UserRole;
import com.tymelyne.dtos.users.UserDto;
import com.tymelyne.dtos.users.UserRegistrationDto;

import org.springframework.stereotype.Component;

/**
 * Transformer for converting between User entity and UserDto
 */
@Component
public class UserTransformer implements BaseTransformer<UserDto, User> {

    public User createUserFromRegistrationDto(UserRegistrationDto registrationDto) {
        User user = new User();

        user.setEmail(registrationDto.getEmail());
        user.setFirstName(registrationDto.getFirstName());
        user.setLastName(registrationDto.getLastName());
        user.setPhoneNumber(registrationDto.getPhoneNumber());
        user.setActive(true);
        long currentTime = System.currentTimeMillis();
        user.setCreatedAt(currentTime);
        user.setUpdatedAt(currentTime);
        user.setLastLoginAt(currentTime);
        user.setUserRole(UserRole.STUDENT);
        return user;
    }

    @Override
    public User dtoToEntity(UserDto dto) {
        if (dto == null) {
            return null;
        }
        
        User user = new User();
        user.setId(dto.getId());
        user.setEmail(dto.getEmail());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setActive(dto.isActive());
        user.setCreatedAt(dto.getCreatedAt());
        user.setUpdatedAt(dto.getUpdatedAt());
        user.setLastLoginAt(dto.getLastLoginAt());
        user.setMemberIds(dto.getMemberIds());
        user.setUserRole(dto.getUserRole());
        
        return user;
    }

    @Override
    public UserDto entityToDto(User entity) {
        if (entity == null) {
            return null;
        }
        
        UserDto dto = new UserDto();
        dto.setId(entity.getId());
        dto.setEmail(entity.getEmail());
        dto.setFirstName(entity.getFirstName());
        dto.setLastName(entity.getLastName());
        dto.setPhoneNumber(entity.getPhoneNumber());
        dto.setActive(entity.isActive());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        dto.setLastLoginAt(entity.getLastLoginAt());
        dto.setMemberIds(entity.getMemberIds());
        dto.setUserRole(entity.getUserRole());
        
        return dto;
    }
    
    /**
     * Transform UserDto to User entity for creation (without ID)
     * @param dto the UserDto
     * @return User entity ready for creation
     */
    public User dtoToEntityForCreation(UserDto dto) {
        User user = dtoToEntity(dto);
        if (user != null) {
            user.setId(null); // Let the database generate the ID
            long currentTime = System.currentTimeMillis();
            user.setCreatedAt(currentTime);
            user.setUpdatedAt(currentTime);
        }
        return user;
    }
    
    /**
     * Transform UserDto to User entity for update (preserves creation time)
     * @param dto the UserDto
     * @param existingUser the existing user entity
     * @return User entity ready for update
     */
    public User dtoToEntityForUpdate(UserDto dto, User existingUser) {
        User user = dtoToEntity(dto);
        if (user != null && existingUser != null) {
            user.setCreatedAt(existingUser.getCreatedAt()); // Preserve creation time
            user.setUpdatedAt(System.currentTimeMillis()); // Update modification time
        }
        return user;
    }
}
