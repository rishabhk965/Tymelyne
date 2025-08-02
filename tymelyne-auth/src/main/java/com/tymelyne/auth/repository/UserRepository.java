package com.tymelyne.auth.repository;

import com.tymelyne.beans.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity
 */
@Repository
public interface UserRepository extends MongoRepository<User, String> {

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
}
