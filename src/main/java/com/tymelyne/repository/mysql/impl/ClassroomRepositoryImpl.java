package com.tymelyne.repository.mysql.impl;

import com.tymelyne.beans.batches.Classroom;
import com.tymelyne.repository.mysql.ClassroomRepository;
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
 * MySQL implementation of ClassroomRepository using JdbcTemplate
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class ClassroomRepositoryImpl implements ClassroomRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final String TABLE_NAME = "classrooms";
    
    // SQL Queries
    private static final String INSERT_CLASSROOM = 
        "INSERT INTO " + TABLE_NAME + " (id, grade, section, school_id, classroom_member_ids, students_count, creator_id) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?)";
    
    private static final String UPDATE_CLASSROOM = 
        "UPDATE " + TABLE_NAME + " SET grade = ?, section = ?, school_id = ?, classroom_member_ids = ?, students_count = ?, creator_id = ? " +
        "WHERE id = ?";
    
    private static final String SELECT_BY_ID = 
        "SELECT * FROM " + TABLE_NAME + " WHERE id = ?";
    
    private static final String SELECT_ALL = 
        "SELECT * FROM " + TABLE_NAME;
    
    private static final String SELECT_BY_SCHOOL_ID = 
        "SELECT * FROM " + TABLE_NAME + " WHERE school_id = ?";
    
    private static final String SELECT_BY_SCHOOL_GRADE_SECTION = 
        "SELECT * FROM " + TABLE_NAME + " WHERE school_id = ? AND grade = ? AND section = ?";
    
    private static final String SELECT_BY_GRADE = 
        "SELECT * FROM " + TABLE_NAME + " WHERE grade = ?";
    
    private static final String SELECT_BY_CREATOR_ID = 
        "SELECT * FROM " + TABLE_NAME + " WHERE creator_id = ?";
    
    private static final String DELETE_BY_ID = 
        "DELETE FROM " + TABLE_NAME + " WHERE id = ?";
    
    private static final String EXISTS_BY_ID = 
        "SELECT COUNT(*) FROM " + TABLE_NAME + " WHERE id = ?";
    
    private static final String EXISTS_BY_SCHOOL_GRADE_SECTION = 
        "SELECT COUNT(*) FROM " + TABLE_NAME + " WHERE school_id = ? AND grade = ? AND section = ?";
    
    private static final String COUNT_ALL = 
        "SELECT COUNT(*) FROM " + TABLE_NAME;
    
    private static final String UPDATE_STUDENTS_COUNT = 
        "UPDATE " + TABLE_NAME + " SET students_count = ? WHERE id = ?";
    
    private static final String UPDATE_MEMBER_IDS = 
        "UPDATE " + TABLE_NAME + " SET classroom_member_ids = ? WHERE id = ?";

    // Row Mapper
    private final RowMapper<Classroom> classroomRowMapper = new RowMapper<Classroom>() {
        @Override
        public Classroom mapRow(ResultSet rs, int rowNum) throws SQLException {
            Classroom classroom = new Classroom();
            classroom.setId(rs.getString("id"));
            classroom.setGrade(rs.getString("grade"));
            classroom.setSection(rs.getString("section"));
            classroom.setSchoolId(rs.getString("school_id"));
            classroom.setStudentsCount(rs.getObject("students_count", Long.class));
            classroom.setCreatorId(rs.getString("creator_id"));
            
            // Parse member IDs from comma-separated string
            String memberIdsStr = rs.getString("classroom_member_ids");
            if (memberIdsStr != null && !memberIdsStr.trim().isEmpty()) {
                classroom.setClassroomMemberIds(Arrays.asList(memberIdsStr.split(",")));
            }
            
            return classroom;
        }
    };

    @Override
    public Classroom save(Classroom classroom) {
        try {
            if (classroom.getId() == null) {
                classroom.setId(UUID.randomUUID().toString());
            }
            
            String memberIdsStr = classroom.getClassroomMemberIds() != null ? 
                String.join(",", classroom.getClassroomMemberIds()) : "";
            
            jdbcTemplate.update(INSERT_CLASSROOM,
                classroom.getId(),
                classroom.getGrade(),
                classroom.getSection(),
                classroom.getSchoolId(),
                memberIdsStr,
                classroom.getStudentsCount(),
                classroom.getCreatorId()
            );
            
            log.info("Classroom saved successfully with ID: {}", classroom.getId());
            return classroom;
        } catch (Exception e) {
            log.error("Error saving classroom: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to save classroom", e);
        }
    }

    @Override
    public Classroom update(Classroom classroom) {
        try {
            String memberIdsStr = classroom.getClassroomMemberIds() != null ? 
                String.join(",", classroom.getClassroomMemberIds()) : "";
            
            int rowsAffected = jdbcTemplate.update(UPDATE_CLASSROOM,
                classroom.getGrade(),
                classroom.getSection(),
                classroom.getSchoolId(),
                memberIdsStr,
                classroom.getStudentsCount(),
                classroom.getCreatorId(),
                classroom.getId()
            );
            
            if (rowsAffected == 0) {
                throw new RuntimeException("Classroom not found with ID: " + classroom.getId());
            }
            
            log.info("Classroom updated successfully with ID: {}", classroom.getId());
            return classroom;
        } catch (Exception e) {
            log.error("Error updating classroom: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to update classroom", e);
        }
    }

    @Override
    public Optional<Classroom> findById(String id) {
        try {
            List<Classroom> classrooms = jdbcTemplate.query(SELECT_BY_ID, classroomRowMapper, id);
            return classrooms.isEmpty() ? Optional.empty() : Optional.of(classrooms.get(0));
        } catch (Exception e) {
            log.error("Error finding classroom by ID {}: {}", id, e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public List<Classroom> findAll() {
        try {
            return jdbcTemplate.query(SELECT_ALL, classroomRowMapper);
        } catch (Exception e) {
            log.error("Error finding all classrooms: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to find all classrooms", e);
        }
    }

    @Override
    public boolean deleteById(String id) {
        try {
            int rowsAffected = jdbcTemplate.update(DELETE_BY_ID, id);
            boolean deleted = rowsAffected > 0;
            if (deleted) {
                log.info("Classroom deleted successfully with ID: {}", id);
            }
            return deleted;
        } catch (Exception e) {
            log.error("Error deleting classroom by ID {}: {}", id, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean existsById(String id) {
        try {
            Integer count = jdbcTemplate.queryForObject(EXISTS_BY_ID, Integer.class, id);
            return count != null && count > 0;
        } catch (Exception e) {
            log.error("Error checking if classroom exists by ID {}: {}", id, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public long count() {
        try {
            Long count = jdbcTemplate.queryForObject(COUNT_ALL, Long.class);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("Error counting classrooms: {}", e.getMessage(), e);
            return 0;
        }
    }

    @Override
    public List<Classroom> findBySchoolId(String schoolId) {
        try {
            return jdbcTemplate.query(SELECT_BY_SCHOOL_ID, classroomRowMapper, schoolId);
        } catch (Exception e) {
            log.error("Error finding classrooms by school ID {}: {}", schoolId, e.getMessage(), e);
            throw new RuntimeException("Failed to find classrooms by school ID", e);
        }
    }

    @Override
    public Optional<Classroom> findBySchoolIdAndGradeAndSection(String schoolId, String grade, String section) {
        try {
            List<Classroom> classrooms = jdbcTemplate.query(SELECT_BY_SCHOOL_GRADE_SECTION, 
                classroomRowMapper, schoolId, grade, section);
            return classrooms.isEmpty() ? Optional.empty() : Optional.of(classrooms.get(0));
        } catch (Exception e) {
            log.error("Error finding classroom by school ID {}, grade {}, section {}: {}", 
                schoolId, grade, section, e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public List<Classroom> findByGrade(String grade) {
        try {
            return jdbcTemplate.query(SELECT_BY_GRADE, classroomRowMapper, grade);
        } catch (Exception e) {
            log.error("Error finding classrooms by grade {}: {}", grade, e.getMessage(), e);
            throw new RuntimeException("Failed to find classrooms by grade", e);
        }
    }

    @Override
    public List<Classroom> findByCreatorId(String creatorId) {
        try {
            return jdbcTemplate.query(SELECT_BY_CREATOR_ID, classroomRowMapper, creatorId);
        } catch (Exception e) {
            log.error("Error finding classrooms by creator ID {}: {}", creatorId, e.getMessage(), e);
            throw new RuntimeException("Failed to find classrooms by creator ID", e);
        }
    }

    @Override
    public boolean updateStudentsCount(String classroomId, Long studentsCount) {
        try {
            int rowsAffected = jdbcTemplate.update(UPDATE_STUDENTS_COUNT, studentsCount, classroomId);
            boolean updated = rowsAffected > 0;
            if (updated) {
                log.info("Students count updated successfully for classroom ID: {}", classroomId);
            }
            return updated;
        } catch (Exception e) {
            log.error("Error updating students count for classroom ID {}: {}", classroomId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean addMemberToClassroom(String classroomId, String memberId) {
        try {
            Optional<Classroom> classroomOpt = findById(classroomId);
            if (classroomOpt.isPresent()) {
                Classroom classroom = classroomOpt.get();
                List<String> memberIds = classroom.getClassroomMemberIds();
                if (memberIds != null && !memberIds.contains(memberId)) {
                    memberIds.add(memberId);
                    String memberIdsStr = String.join(",", memberIds);
                    int rowsAffected = jdbcTemplate.update(UPDATE_MEMBER_IDS, memberIdsStr, classroomId);
                    boolean updated = rowsAffected > 0;
                    if (updated) {
                        log.info("Member {} added to classroom {}", memberId, classroomId);
                    }
                    return updated;
                }
            }
            return false;
        } catch (Exception e) {
            log.error("Error adding member {} to classroom {}: {}", memberId, classroomId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean removeMemberFromClassroom(String classroomId, String memberId) {
        try {
            Optional<Classroom> classroomOpt = findById(classroomId);
            if (classroomOpt.isPresent()) {
                Classroom classroom = classroomOpt.get();
                List<String> memberIds = classroom.getClassroomMemberIds();
                if (memberIds != null && memberIds.contains(memberId)) {
                    memberIds.remove(memberId);
                    String memberIdsStr = String.join(",", memberIds);
                    int rowsAffected = jdbcTemplate.update(UPDATE_MEMBER_IDS, memberIdsStr, classroomId);
                    boolean updated = rowsAffected > 0;
                    if (updated) {
                        log.info("Member {} removed from classroom {}", memberId, classroomId);
                    }
                    return updated;
                }
            }
            return false;
        } catch (Exception e) {
            log.error("Error removing member {} from classroom {}: {}", memberId, classroomId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public List<String> getClassroomMemberIds(String classroomId) {
        try {
            Optional<Classroom> classroomOpt = findById(classroomId);
            return classroomOpt.map(Classroom::getClassroomMemberIds).orElse(List.of());
        } catch (Exception e) {
            log.error("Error getting member IDs for classroom {}: {}", classroomId, e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public boolean existsBySchoolIdAndGradeAndSection(String schoolId, String grade, String section) {
        try {
            Integer count = jdbcTemplate.queryForObject(EXISTS_BY_SCHOOL_GRADE_SECTION, 
                Integer.class, schoolId, grade, section);
            return count != null && count > 0;
        } catch (Exception e) {
            log.error("Error checking if classroom exists by school ID {}, grade {}, section {}: {}", 
                schoolId, grade, section, e.getMessage(), e);
            return false;
        }
    }
}
