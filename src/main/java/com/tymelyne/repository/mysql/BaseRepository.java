package com.tymelyne.repository.mysql;

import java.util.List;
import java.util.Optional;

/**
 * Base repository interface for MySQL operations
 * @param <T> Entity type
 * @param <ID> ID type
 */
public interface BaseRepository<T, ID> {
    
    /**
     * Save entity to database
     * @param entity the entity to save
     * @return saved entity with generated ID
     */
    T save(T entity);
    
    /**
     * Update existing entity
     * @param entity the entity to update
     * @return updated entity
     */
    T update(T entity);
    
    /**
     * Find entity by ID
     * @param id the entity ID
     * @return Optional containing the entity if found
     */
    Optional<T> findById(ID id);
    
    /**
     * Find all entities
     * @return List of all entities
     */
    List<T> findAll();
    
    /**
     * Delete entity by ID
     * @param id the entity ID
     * @return true if deleted, false if not found
     */
    boolean deleteById(ID id);
    
    /**
     * Check if entity exists by ID
     * @param id the entity ID
     * @return true if exists, false otherwise
     */
    boolean existsById(ID id);
    
    /**
     * Count total number of entities
     * @return total count
     */
    long count();
}
