package com.tymelyne.repository.mysql.impl;

import com.tymelyne.beans.members.ClassroomMember;
import com.tymelyne.beans.enums.UserRole;
import com.tymelyne.repository.mysql.ClassroomMemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * MySQL implementation of ClassroomMemberRepository using JdbcTemplate
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class ClassroomMemberRepositoryImpl implements ClassroomMemberRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final String TABLE_NAME = "classroom_members";
    
    // SQL Queries
    private static final String INSERT_MEMBER = 
        "INSERT INTO " + TABLE_NAME + " (id, user_id, role, joined_date, inactive, classroom_id) " +
        "VALUES (?, ?, ?, ?, ?, ?)";
    
    private static final String UPDATE_MEMBER = 
        "UPDATE " + TABLE_NAME + " SET user_id = ?, role = ?, joined_date = ?, inactive = ?, classroom_id = ? " +
        "WHERE id = ?";
    
    private static final String SELECT_BY_ID = 
        "SELECT * FROM " + TABLE_NAME + " WHERE id = ?";
    
    private static final String SELECT_ALL = 
        "SELECT * FROM " + TABLE_NAME;
    
    private static final String SELECT_BY_CLASSROOM_ID = 
        "SELECT * FROM " + TABLE_NAME + " WHERE classroom_id = ?";
    
    private static final String SELECT_BY_USER_ID = 
        "SELECT * FROM " + TABLE_NAME + " WHERE user_id = ?";
    
    private static final String SELECT_BY_USER_AND_CLASSROOM = 
        "SELECT * FROM " + TABLE_NAME + " WHERE user_id = ? AND classroom_id = ?";
    
    private static final String SELECT_BY_CLASSROOM_AND_ROLE = 
        "SELECT * FROM " + TABLE_NAME + " WHERE classroom_id = ? AND role = ?";
    
    private static final String SELECT_BY_CLASSROOM_AND_INACTIVE = 
        "SELECT * FROM " + TABLE_NAME + " WHERE classroom_id = ? AND inactive = ?";
    
    private static final String DELETE_BY_ID = 
        "DELETE FROM " + TABLE_NAME + " WHERE id = ?";
    
    private static final String DELETE_BY_USER_AND_CLASSROOM = 
        "DELETE FROM " + TABLE_NAME + " WHERE user_id = ? AND classroom_id = ?";
    
    private static final String EXISTS_BY_ID = 
        "SELECT COUNT(*) FROM " + TABLE_NAME + " WHERE id = ?";
    
    private static final String EXISTS_BY_USER_AND_CLASSROOM = 
        "SELECT COUNT(*) FROM " + TABLE_NAME + " WHERE user_id = ? AND classroom_id = ?";
    
    private static final String COUNT_ALL = 
        "SELECT COUNT(*) FROM " + TABLE_NAME;
    
    private static final String COUNT_ACTIVE_MEMBERS = 
        "SELECT COUNT(*) FROM " + TABLE_NAME + " WHERE classroom_id = ? AND inactive = false";
    
    private static final String COUNT_BY_CLASSROOM_AND_ROLE = 
        "SELECT COUNT(*) FROM " + TABLE_NAME + " WHERE classroom_id = ? AND role = ?";
    
    private static final String UPDATE_ROLE = 
        "UPDATE " + TABLE_NAME + " SET role = ? WHERE id = ?";
    
    private static final String UPDATE_INACTIVE_STATUS = 
        "UPDATE " + TABLE_NAME + " SET inactive = ? WHERE id = ?";

    // Row Mapper
    private final RowMapper<ClassroomMember> memberRowMapper = new RowMapper<ClassroomMember>() {
        @Override
        public ClassroomMember mapRow(ResultSet rs, int rowNum) throws SQLException {
            ClassroomMember member = new ClassroomMember();
            member.setId(rs.getString("id"));
            member.setUserId(rs.getString("user_id"));
            member.setJoinedDate(rs.getLong("joined_date"));
            member.setInactive(rs.getBoolean("inactive"));
            member.setClassroomId(rs.getString("classroom_id"));
            
            String roleStr = rs.getString("role");
            if (roleStr != null) {
                member.setRole(UserRole.valueOf(roleStr));
            }
            
            return member;
        }
    };

    @Override
    public ClassroomMember save(ClassroomMember member) {
        try {
            if (member.getId() == null) {
                member.setId(UUID.randomUUID().toString());
            }
            
            if (member.getJoinedDate() == 0) {
                member.setJoinedDate(System.currentTimeMillis());
            }
            
            jdbcTemplate.update(INSERT_MEMBER,
                member.getId(),
                member.getUserId(),
                member.getRole() != null ? member.getRole().name() : null,
                member.getJoinedDate(),
                member.isInactive(),
                member.getClassroomId()
            );
            
            log.info("ClassroomMember saved successfully with ID: {}", member.getId());
            return member;
        } catch (Exception e) {
            log.error("Error saving classroom member: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to save classroom member", e);
        }
    }

    @Override
    public ClassroomMember update(ClassroomMember member) {
        try {
            int rowsAffected = jdbcTemplate.update(UPDATE_MEMBER,
                member.getUserId(),
                member.getRole() != null ? member.getRole().name() : null,
                member.getJoinedDate(),
                member.isInactive(),
                member.getClassroomId(),
                member.getId()
            );
            
            if (rowsAffected == 0) {
                throw new RuntimeException("ClassroomMember not found with ID: " + member.getId());
            }
            
            log.info("ClassroomMember updated successfully with ID: {}", member.getId());
            return member;
        } catch (Exception e) {
            log.error("Error updating classroom member: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to update classroom member", e);
        }
    }

    @Override
    public Optional<ClassroomMember> findById(String id) {
        try {
            List<ClassroomMember> members = jdbcTemplate.query(SELECT_BY_ID, memberRowMapper, id);
            return members.isEmpty() ? Optional.empty() : Optional.of(members.get(0));
        } catch (Exception e) {
            log.error("Error finding classroom member by ID {}: {}", id, e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public List<ClassroomMember> findAll() {
        try {
            return jdbcTemplate.query(SELECT_ALL, memberRowMapper);
        } catch (Exception e) {
            log.error("Error finding all classroom members: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to find all classroom members", e);
        }
    }

    @Override
    public boolean deleteById(String id) {
        try {
            int rowsAffected = jdbcTemplate.update(DELETE_BY_ID, id);
            boolean deleted = rowsAffected > 0;
            if (deleted) {
                log.info("ClassroomMember deleted successfully with ID: {}", id);
            }
            return deleted;
        } catch (Exception e) {
            log.error("Error deleting classroom member by ID {}: {}", id, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean existsById(String id) {
        try {
            Integer count = jdbcTemplate.queryForObject(EXISTS_BY_ID, Integer.class, id);
            return count != null && count > 0;
        } catch (Exception e) {
            log.error("Error checking if classroom member exists by ID {}: {}", id, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public long count() {
        try {
            Long count = jdbcTemplate.queryForObject(COUNT_ALL, Long.class);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("Error counting classroom members: {}", e.getMessage(), e);
            return 0;
        }
    }

    @Override
    public List<ClassroomMember> findByClassroomId(String classroomId) {
        try {
            return jdbcTemplate.query(SELECT_BY_CLASSROOM_ID, memberRowMapper, classroomId);
        } catch (Exception e) {
            log.error("Error finding classroom members by classroom ID {}: {}", classroomId, e.getMessage(), e);
            throw new RuntimeException("Failed to find classroom members by classroom ID", e);
        }
    }

    @Override
    public List<ClassroomMember> findByUserId(String userId) {
        try {
            return jdbcTemplate.query(SELECT_BY_USER_ID, memberRowMapper, userId);
        } catch (Exception e) {
            log.error("Error finding classroom members by user ID {}: {}", userId, e.getMessage(), e);
            throw new RuntimeException("Failed to find classroom members by user ID", e);
        }
    }

    @Override
    public Optional<ClassroomMember> findByUserIdAndClassroomId(String userId, String classroomId) {
        try {
            List<ClassroomMember> members = jdbcTemplate.query(SELECT_BY_USER_AND_CLASSROOM, 
                memberRowMapper, userId, classroomId);
            return members.isEmpty() ? Optional.empty() : Optional.of(members.get(0));
        } catch (Exception e) {
            log.error("Error finding classroom member by user ID {} and classroom ID {}: {}", 
                userId, classroomId, e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public List<ClassroomMember> findByClassroomIdAndRole(String classroomId, UserRole role) {
        try {
            return jdbcTemplate.query(SELECT_BY_CLASSROOM_AND_ROLE, memberRowMapper, classroomId, role.name());
        } catch (Exception e) {
            log.error("Error finding classroom members by classroom ID {} and role {}: {}", 
                classroomId, role, e.getMessage(), e);
            throw new RuntimeException("Failed to find classroom members by classroom ID and role", e);
        }
    }

    @Override
    public List<ClassroomMember> findByClassroomIdAndInactive(String classroomId, boolean inactive) {
        try {
            return jdbcTemplate.query(SELECT_BY_CLASSROOM_AND_INACTIVE, memberRowMapper, classroomId, inactive);
        } catch (Exception e) {
            log.error("Error finding classroom members by classroom ID {} and inactive status {}: {}", 
                classroomId, inactive, e.getMessage(), e);
            throw new RuntimeException("Failed to find classroom members by classroom ID and inactive status", e);
        }
    }

    @Override
    public boolean existsByUserIdAndClassroomId(String userId, String classroomId) {
        try {
            Integer count = jdbcTemplate.queryForObject(EXISTS_BY_USER_AND_CLASSROOM, 
                Integer.class, userId, classroomId);
            return count != null && count > 0;
        } catch (Exception e) {
            log.error("Error checking if classroom member exists by user ID {} and classroom ID {}: {}", 
                userId, classroomId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean updateMemberRole(String memberId, UserRole role) {
        try {
            int rowsAffected = jdbcTemplate.update(UPDATE_ROLE, role.name(), memberId);
            boolean updated = rowsAffected > 0;
            if (updated) {
                log.info("Member role updated successfully for ID: {}", memberId);
            }
            return updated;
        } catch (Exception e) {
            log.error("Error updating role for member ID {}: {}", memberId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean deactivateMember(String memberId) {
        try {
            int rowsAffected = jdbcTemplate.update(UPDATE_INACTIVE_STATUS, true, memberId);
            boolean updated = rowsAffected > 0;
            if (updated) {
                log.info("Member deactivated successfully with ID: {}", memberId);
            }
            return updated;
        } catch (Exception e) {
            log.error("Error deactivating member ID {}: {}", memberId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean activateMember(String memberId) {
        try {
            int rowsAffected = jdbcTemplate.update(UPDATE_INACTIVE_STATUS, false, memberId);
            boolean updated = rowsAffected > 0;
            if (updated) {
                log.info("Member activated successfully with ID: {}", memberId);
            }
            return updated;
        } catch (Exception e) {
            log.error("Error activating member ID {}: {}", memberId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean deleteByUserIdAndClassroomId(String userId, String classroomId) {
        try {
            int rowsAffected = jdbcTemplate.update(DELETE_BY_USER_AND_CLASSROOM, userId, classroomId);
            boolean deleted = rowsAffected > 0;
            if (deleted) {
                log.info("ClassroomMember deleted successfully for user {} and classroom {}", userId, classroomId);
            }
            return deleted;
        } catch (Exception e) {
            log.error("Error deleting classroom member by user ID {} and classroom ID {}: {}", 
                userId, classroomId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public long countActiveMembers(String classroomId) {
        try {
            Long count = jdbcTemplate.queryForObject(COUNT_ACTIVE_MEMBERS, Long.class, classroomId);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("Error counting active members for classroom {}: {}", classroomId, e.getMessage(), e);
            return 0;
        }
    }

    @Override
    public long countByClassroomIdAndRole(String classroomId, UserRole role) {
        try {
            Long count = jdbcTemplate.queryForObject(COUNT_BY_CLASSROOM_AND_ROLE, 
                Long.class, classroomId, role.name());
            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("Error counting members by classroom {} and role {}: {}", 
                classroomId, role, e.getMessage(), e);
            return 0;
        }
    }
}
