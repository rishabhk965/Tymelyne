package com.tymelyne.repository.mysql;

import com.tymelyne.beans.User;
import com.tymelyne.beans.enums.UserRole;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity MySQL operations
 */
public interface UserRepository extends BaseRepository<User, String> {
    
    /**
     * Find user by email
     * @param email the email to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Find user by email and active status
     * @param email the email to search for
     * @param isActive the active status
     * @return Optional containing the user if found
     */
    Optional<User> findByEmailAndIsActive(String email, boolean isActive);
    
    /**
     * Check if user exists by email
     * @param email the email to check
     * @return true if user exists, false otherwise
     */
    boolean existsByEmail(String email);
    
    /**
     * Find users by active status
     * @param isActive the active status
     * @return List of users with the specified active status
     */
    List<User> findByIsActive(boolean isActive);
    
    /**
     * Find users by role
     * @param userRole the user role
     * @return List of users with the specified role
     */
    List<User> findByUserRole(UserRole userRole);
    
    /**
     * Find users by phone number
     * @param phoneNumber the phone number
     * @return Optional containing the user if found
     */
    Optional<User> findByPhoneNumber(String phoneNumber);
    
    /**
     * Update user last login time
     * @param userId the user ID
     * @param lastLoginAt the last login timestamp
     * @return true if updated successfully
     */
    boolean updateLastLoginAt(String userId, Long lastLoginAt);
    
    /**
     * Deactivate user
     * @param userId the user ID
     * @return true if deactivated successfully
     */
    boolean deactivateUser(String userId);
    
    /**
     * Activate user
     * @param userId the user ID
     * @return true if activated successfully
     */
    boolean activateUser(String userId);
}
