package com.tymelyne.repository;

import com.tymelyne.beans.enums.UserRole;
import com.tymelyne.beans.UserRoleSession;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for UserRoleSession entity
 */
@Repository
public interface UserRoleSessionRepository extends MongoRepository<UserRoleSession, String> {

    /**
     * Find user role session by user ID and role
     * @param userId the user ID
     * @param role the role
     * @return Optional containing the user role session if found
     */
    Optional<UserRoleSession> findByUserIdAndRole(String userId, UserRole role);

    /**
     * Find all role sessions for a user
     * @param userId the user ID
     * @return List of user role sessions
     */
    List<UserRoleSession> findByUserId(String userId);

    /**
     * Find current active session for a user
     * @param userId the user ID
     * @param isCurrentSession true for current session
     * @return Optional containing the current session if found
     */
    Optional<UserRoleSession> findByUserIdAndIsCurrentSession(String userId, boolean isCurrentSession);

    /**
     * Find all role sessions for a user ordered by last accessed time
     * @param userId the user ID
     * @return List of user role sessions ordered by last accessed time desc
     */
    List<UserRoleSession> findByUserIdOrderByLastAccessedAtDesc(String userId);

    /**
     * Check if user has accessed a specific role before
     * @param userId the user ID
     * @param role the role
     * @return true if user has accessed this role before
     */
    boolean existsByUserIdAndRole(String userId, UserRole role);

    /**
     * Delete all sessions for a user
     * @param userId the user ID
     */
    void deleteByUserId(String userId);

    /**
     * Find users who have used a specific role
     * @param role the role
     * @return List of user role sessions for the specified role
     */
    List<UserRoleSession> findByRole(UserRole role);
}
