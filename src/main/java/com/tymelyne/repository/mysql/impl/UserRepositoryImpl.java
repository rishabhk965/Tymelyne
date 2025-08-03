package com.tymelyne.repository.mysql.impl;

import com.tymelyne.beans.User;
import com.tymelyne.beans.enums.UserRole;
import com.tymelyne.repository.mysql.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * MySQL implementation of UserRepository using JdbcTemplate
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class UserRepositoryImpl implements UserRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final String TABLE_NAME = "users";
    
    // SQL Queries
    private static final String INSERT_USER = 
        "INSERT INTO " + TABLE_NAME + " (id, email, first_name, last_name, phone_number, is_active, created_at, updated_at, last_login_at, member_ids, user_role) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String UPDATE_USER = 
        "UPDATE " + TABLE_NAME + " SET email = ?, first_name = ?, last_name = ?, phone_number = ?, is_active = ?, updated_at = ?, last_login_at = ?, member_ids = ?, user_role = ? " +
        "WHERE id = ?";
    
    private static final String SELECT_BY_ID = 
        "SELECT * FROM " + TABLE_NAME + " WHERE id = ?";
    
    private static final String SELECT_ALL = 
        "SELECT * FROM " + TABLE_NAME;
    
    private static final String SELECT_BY_EMAIL = 
        "SELECT * FROM " + TABLE_NAME + " WHERE email = ?";
    
    private static final String SELECT_BY_EMAIL_AND_ACTIVE = 
        "SELECT * FROM " + TABLE_NAME + " WHERE email = ? AND is_active = ?";
    
    private static final String SELECT_BY_ACTIVE = 
        "SELECT * FROM " + TABLE_NAME + " WHERE is_active = ?";
    
    private static final String SELECT_BY_ROLE = 
        "SELECT * FROM " + TABLE_NAME + " WHERE user_role = ?";
    
    private static final String SELECT_BY_PHONE = 
        "SELECT * FROM " + TABLE_NAME + " WHERE phone_number = ?";
    
    private static final String DELETE_BY_ID = 
        "DELETE FROM " + TABLE_NAME + " WHERE id = ?";
    
    private static final String EXISTS_BY_ID = 
        "SELECT COUNT(*) FROM " + TABLE_NAME + " WHERE id = ?";
    
    private static final String EXISTS_BY_EMAIL = 
        "SELECT COUNT(*) FROM " + TABLE_NAME + " WHERE email = ?";
    
    private static final String COUNT_ALL = 
        "SELECT COUNT(*) FROM " + TABLE_NAME;
    
    private static final String UPDATE_LAST_LOGIN = 
        "UPDATE " + TABLE_NAME + " SET last_login_at = ?, updated_at = ? WHERE id = ?";
    
    private static final String UPDATE_ACTIVE_STATUS = 
        "UPDATE " + TABLE_NAME + " SET is_active = ?, updated_at = ? WHERE id = ?";

    // Row Mapper
    private final RowMapper<User> userRowMapper = new RowMapper<User>() {
        @Override
        public User mapRow(ResultSet rs, int rowNum) throws SQLException {
            User user = new User();
            user.setId(rs.getString("id"));
            user.setEmail(rs.getString("email"));
            user.setFirstName(rs.getString("first_name"));
            user.setLastName(rs.getString("last_name"));
            user.setPhoneNumber(rs.getString("phone_number"));
            user.setActive(rs.getBoolean("is_active"));
            user.setCreatedAt(rs.getLong("created_at"));
            user.setUpdatedAt(rs.getLong("updated_at"));
            user.setLastLoginAt(rs.getObject("last_login_at", Long.class));
            
            // Parse member IDs from comma-separated string
            String memberIdsStr = rs.getString("member_ids");
            if (memberIdsStr != null && !memberIdsStr.trim().isEmpty()) {
                user.setMemberIds(Arrays.asList(memberIdsStr.split(",")));
            }
            
            String roleStr = rs.getString("user_role");
            if (roleStr != null) {
                user.setUserRole(UserRole.valueOf(roleStr));
            }
            
            return user;
        }
    };

    @Override
    public User save(User user) {
        try {
            if (user.getId() == null) {
                user.setId(UUID.randomUUID().toString());
            }
            
            long currentTime = System.currentTimeMillis();
            user.setCreatedAt(currentTime);
            user.setUpdatedAt(currentTime);
            
            String memberIdsStr = user.getMemberIds() != null ? String.join(",", user.getMemberIds()) : "";
            
            jdbcTemplate.update(INSERT_USER,
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhoneNumber(),
                user.isActive(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.getLastLoginAt(),
                memberIdsStr,
                user.getUserRole().name()
            );
            
            log.info("User saved successfully with ID: {}", user.getId());
            return user;
        } catch (Exception e) {
            log.error("Error saving user: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to save user", e);
        }
    }

    @Override
    public User update(User user) {
        try {
            user.setUpdatedAt(System.currentTimeMillis());
            
            String memberIdsStr = user.getMemberIds() != null ? String.join(",", user.getMemberIds()) : "";
            
            int rowsAffected = jdbcTemplate.update(UPDATE_USER,
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhoneNumber(),
                user.isActive(),
                user.getUpdatedAt(),
                user.getLastLoginAt(),
                memberIdsStr,
                user.getUserRole().name(),
                user.getId()
            );
            
            if (rowsAffected == 0) {
                throw new RuntimeException("User not found with ID: " + user.getId());
            }
            
            log.info("User updated successfully with ID: {}", user.getId());
            return user;
        } catch (Exception e) {
            log.error("Error updating user: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to update user", e);
        }
    }

    @Override
    public Optional<User> findById(String id) {
        try {
            List<User> users = jdbcTemplate.query(SELECT_BY_ID, userRowMapper, id);
            return users.isEmpty() ? Optional.empty() : Optional.of(users.get(0));
        } catch (Exception e) {
            log.error("Error finding user by ID {}: {}", id, e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public List<User> findAll() {
        try {
            return jdbcTemplate.query(SELECT_ALL, userRowMapper);
        } catch (Exception e) {
            log.error("Error finding all users: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to find all users", e);
        }
    }

    @Override
    public boolean deleteById(String id) {
        try {
            int rowsAffected = jdbcTemplate.update(DELETE_BY_ID, id);
            boolean deleted = rowsAffected > 0;
            if (deleted) {
                log.info("User deleted successfully with ID: {}", id);
            }
            return deleted;
        } catch (Exception e) {
            log.error("Error deleting user by ID {}: {}", id, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean existsById(String id) {
        try {
            Integer count = jdbcTemplate.queryForObject(EXISTS_BY_ID, Integer.class, id);
            return count != null && count > 0;
        } catch (Exception e) {
            log.error("Error checking if user exists by ID {}: {}", id, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public long count() {
        try {
            Long count = jdbcTemplate.queryForObject(COUNT_ALL, Long.class);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("Error counting users: {}", e.getMessage(), e);
            return 0;
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        try {
            List<User> users = jdbcTemplate.query(SELECT_BY_EMAIL, userRowMapper, email);
            return users.isEmpty() ? Optional.empty() : Optional.of(users.get(0));
        } catch (Exception e) {
            log.error("Error finding user by email {}: {}", email, e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public Optional<User> findByEmailAndIsActive(String email, boolean isActive) {
        try {
            List<User> users = jdbcTemplate.query(SELECT_BY_EMAIL_AND_ACTIVE, userRowMapper, email, isActive);
            return users.isEmpty() ? Optional.empty() : Optional.of(users.get(0));
        } catch (Exception e) {
            log.error("Error finding user by email {} and active status {}: {}", email, isActive, e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        try {
            Integer count = jdbcTemplate.queryForObject(EXISTS_BY_EMAIL, Integer.class, email);
            return count != null && count > 0;
        } catch (Exception e) {
            log.error("Error checking if user exists by email {}: {}", email, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public List<User> findByIsActive(boolean isActive) {
        try {
            return jdbcTemplate.query(SELECT_BY_ACTIVE, userRowMapper, isActive);
        } catch (Exception e) {
            log.error("Error finding users by active status {}: {}", isActive, e.getMessage(), e);
            throw new RuntimeException("Failed to find users by active status", e);
        }
    }

    @Override
    public List<User> findByUserRole(UserRole userRole) {
        try {
            return jdbcTemplate.query(SELECT_BY_ROLE, userRowMapper, userRole.name());
        } catch (Exception e) {
            log.error("Error finding users by role {}: {}", userRole, e.getMessage(), e);
            throw new RuntimeException("Failed to find users by role", e);
        }
    }

    @Override
    public Optional<User> findByPhoneNumber(String phoneNumber) {
        try {
            List<User> users = jdbcTemplate.query(SELECT_BY_PHONE, userRowMapper, phoneNumber);
            return users.isEmpty() ? Optional.empty() : Optional.of(users.get(0));
        } catch (Exception e) {
            log.error("Error finding user by phone number {}: {}", phoneNumber, e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public boolean updateLastLoginAt(String userId, Long lastLoginAt) {
        try {
            int rowsAffected = jdbcTemplate.update(UPDATE_LAST_LOGIN, lastLoginAt, System.currentTimeMillis(), userId);
            boolean updated = rowsAffected > 0;
            if (updated) {
                log.info("User last login updated successfully for ID: {}", userId);
            }
            return updated;
        } catch (Exception e) {
            log.error("Error updating last login for user ID {}: {}", userId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean deactivateUser(String userId) {
        try {
            int rowsAffected = jdbcTemplate.update(UPDATE_ACTIVE_STATUS, false, System.currentTimeMillis(), userId);
            boolean updated = rowsAffected > 0;
            if (updated) {
                log.info("User deactivated successfully with ID: {}", userId);
            }
            return updated;
        } catch (Exception e) {
            log.error("Error deactivating user ID {}: {}", userId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean activateUser(String userId) {
        try {
            int rowsAffected = jdbcTemplate.update(UPDATE_ACTIVE_STATUS, true, System.currentTimeMillis(), userId);
            boolean updated = rowsAffected > 0;
            if (updated) {
                log.info("User activated successfully with ID: {}", userId);
            }
            return updated;
        } catch (Exception e) {
            log.error("Error activating user ID {}: {}", userId, e.getMessage(), e);
            return false;
        }
    }
}
