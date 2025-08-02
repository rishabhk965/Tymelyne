package com.tymelyne.auth.repository;

import com.tymelyne.beans.auth.UserAuth;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for UserAuth entity
 */
@Repository
public interface UserAuthRepository extends MongoRepository<UserAuth, String> {

    /**
     * Find user authentication by user ID
     * @param userId the user ID to search for
     * @return Optional containing the user auth if found
     */
    Optional<UserAuth> findByUserId(String userId);

    /**
     * Check if user auth exists by user ID
     * @param userId the user ID to check
     * @return true if user auth exists, false otherwise
     */
    boolean existsByUserId(String userId);

    /**
     * Delete user auth by user ID
     * @param userId the user ID
     */
    void deleteByUserId(String userId);
}
