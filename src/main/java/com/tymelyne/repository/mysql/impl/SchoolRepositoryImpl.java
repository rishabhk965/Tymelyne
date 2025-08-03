package com.tymelyne.repository.mysql.impl;

import com.tymelyne.beans.institutes.School;
import com.tymelyne.beans.institutes.EducationalInstitution;
import com.tymelyne.beans.enums.SchoolType;
import com.tymelyne.repository.mysql.SchoolRepository;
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
 * MySQL implementation of SchoolRepository using JdbcTemplate
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class SchoolRepositoryImpl implements SchoolRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final String TABLE_NAME = "schools";
    
    // SQL Queries
    private static final String INSERT_SCHOOL = 
        "INSERT INTO " + TABLE_NAME + " (id, name, street, city, state, country, zip_code, references, established_year, affiliated, affiliation_details, admin_id, school_type, principal_id, classroom_ids, school_member_ids, creator_id) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String UPDATE_SCHOOL = 
        "UPDATE " + TABLE_NAME + " SET name = ?, street = ?, city = ?, state = ?, country = ?, zip_code = ?, references = ?, established_year = ?, affiliated = ?, affiliation_details = ?, admin_id = ?, school_type = ?, principal_id = ?, classroom_ids = ?, school_member_ids = ?, creator_id = ? " +
        "WHERE id = ?";
    
    private static final String SELECT_BY_ID = 
        "SELECT * FROM " + TABLE_NAME + " WHERE id = ?";
    
    private static final String SELECT_ALL = 
        "SELECT * FROM " + TABLE_NAME;
    
    private static final String SELECT_BY_NAME = 
        "SELECT * FROM " + TABLE_NAME + " WHERE name LIKE ?";
    
    private static final String SELECT_BY_SCHOOL_TYPE = 
        "SELECT * FROM " + TABLE_NAME + " WHERE school_type = ?";
    
    private static final String SELECT_BY_PRINCIPAL_ID = 
        "SELECT * FROM " + TABLE_NAME + " WHERE principal_id = ?";
    
    private static final String SELECT_BY_CREATOR_ID = 
        "SELECT * FROM " + TABLE_NAME + " WHERE creator_id = ?";
    
    private static final String SELECT_BY_CITY = 
        "SELECT * FROM " + TABLE_NAME + " WHERE city = ?";
    
    private static final String SELECT_BY_STATE = 
        "SELECT * FROM " + TABLE_NAME + " WHERE state = ?";
    
    private static final String SELECT_BY_AFFILIATED = 
        "SELECT * FROM " + TABLE_NAME + " WHERE affiliated = ?";
    
    private static final String DELETE_BY_ID = 
        "DELETE FROM " + TABLE_NAME + " WHERE id = ?";
    
    private static final String EXISTS_BY_ID = 
        "SELECT COUNT(*) FROM " + TABLE_NAME + " WHERE id = ?";
    
    private static final String COUNT_ALL = 
        "SELECT COUNT(*) FROM " + TABLE_NAME;
    
    private static final String UPDATE_PRINCIPAL = 
        "UPDATE " + TABLE_NAME + " SET principal_id = ? WHERE id = ?";
    
    private static final String UPDATE_CLASSROOM_IDS = 
        "UPDATE " + TABLE_NAME + " SET classroom_ids = ? WHERE id = ?";
    
    private static final String UPDATE_MEMBER_IDS = 
        "UPDATE " + TABLE_NAME + " SET school_member_ids = ? WHERE id = ?";

    // Row Mapper
    private final RowMapper<School> schoolRowMapper = new RowMapper<School>() {
        @Override
        public School mapRow(ResultSet rs, int rowNum) throws SQLException {
            School school = new School();
            school.setId(rs.getString("id"));
            school.setName(rs.getString("name"));
            school.setEstablishedYear(rs.getObject("established_year", Integer.class));
            school.setAffiliated(rs.getBoolean("affiliated"));
            school.setAffiliationDetails(rs.getString("affiliation_details"));
            school.setAdminId(rs.getString("admin_id"));
            school.setPrincipalId(rs.getString("principal_id"));
            school.setCreatorId(rs.getString("creator_id"));
            
            // Set address
            EducationalInstitution.Address address = new EducationalInstitution.Address();
            address.setStreet(rs.getString("street"));
            address.setCity(rs.getString("city"));
            address.setState(rs.getString("state"));
            address.setCountry(rs.getString("country"));
            address.setZipCode(rs.getString("zip_code"));
            
            String referencesStr = rs.getString("references");
            if (referencesStr != null && !referencesStr.trim().isEmpty()) {
                address.setReferences(Arrays.asList(referencesStr.split(",")));
            }
            school.setAddress(address);
            
            // Set school type
            String schoolTypeStr = rs.getString("school_type");
            if (schoolTypeStr != null) {
                school.setSchoolType(SchoolType.valueOf(schoolTypeStr));
            }
            
            // Parse classroom IDs from comma-separated string
            String classroomIdsStr = rs.getString("classroom_ids");
            if (classroomIdsStr != null && !classroomIdsStr.trim().isEmpty()) {
                school.setClassroomIds(Arrays.asList(classroomIdsStr.split(",")));
            }
            
            // Parse member IDs from comma-separated string
            String memberIdsStr = rs.getString("school_member_ids");
            if (memberIdsStr != null && !memberIdsStr.trim().isEmpty()) {
                school.setSchoolMemberIds(Arrays.asList(memberIdsStr.split(",")));
            }
            
            return school;
        }
    };

    @Override
    public School save(School school) {
        try {
            if (school.getId() == null) {
                school.setId(UUID.randomUUID().toString());
            }
            
            String classroomIdsStr = school.getClassroomIds() != null ? 
                String.join(",", school.getClassroomIds()) : "";
            String memberIdsStr = school.getSchoolMemberIds() != null ? 
                String.join(",", school.getSchoolMemberIds()) : "";
            String referencesStr = school.getAddress() != null && school.getAddress().getReferences() != null ? 
                String.join(",", school.getAddress().getReferences()) : "";
            
            jdbcTemplate.update(INSERT_SCHOOL,
                school.getId(),
                school.getName(),
                school.getAddress() != null ? school.getAddress().getStreet() : null,
                school.getAddress() != null ? school.getAddress().getCity() : null,
                school.getAddress() != null ? school.getAddress().getState() : null,
                school.getAddress() != null ? school.getAddress().getCountry() : null,
                school.getAddress() != null ? school.getAddress().getZipCode() : null,
                referencesStr,
                school.getEstablishedYear(),
                school.isAffiliated(),
                school.getAffiliationDetails(),
                school.getAdminId(),
                school.getSchoolType() != null ? school.getSchoolType().name() : null,
                school.getPrincipalId(),
                classroomIdsStr,
                memberIdsStr,
                school.getCreatorId()
            );
            
            log.info("School saved successfully with ID: {}", school.getId());
            return school;
        } catch (Exception e) {
            log.error("Error saving school: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to save school", e);
        }
    }

    @Override
    public School update(School school) {
        try {
            String classroomIdsStr = school.getClassroomIds() != null ? 
                String.join(",", school.getClassroomIds()) : "";
            String memberIdsStr = school.getSchoolMemberIds() != null ? 
                String.join(",", school.getSchoolMemberIds()) : "";
            String referencesStr = school.getAddress() != null && school.getAddress().getReferences() != null ? 
                String.join(",", school.getAddress().getReferences()) : "";
            
            int rowsAffected = jdbcTemplate.update(UPDATE_SCHOOL,
                school.getName(),
                school.getAddress() != null ? school.getAddress().getStreet() : null,
                school.getAddress() != null ? school.getAddress().getCity() : null,
                school.getAddress() != null ? school.getAddress().getState() : null,
                school.getAddress() != null ? school.getAddress().getCountry() : null,
                school.getAddress() != null ? school.getAddress().getZipCode() : null,
                referencesStr,
                school.getEstablishedYear(),
                school.isAffiliated(),
                school.getAffiliationDetails(),
                school.getAdminId(),
                school.getSchoolType() != null ? school.getSchoolType().name() : null,
                school.getPrincipalId(),
                classroomIdsStr,
                memberIdsStr,
                school.getCreatorId(),
                school.getId()
            );
            
            if (rowsAffected == 0) {
                throw new RuntimeException("School not found with ID: " + school.getId());
            }
            
            log.info("School updated successfully with ID: {}", school.getId());
            return school;
        } catch (Exception e) {
            log.error("Error updating school: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to update school", e);
        }
    }

    @Override
    public Optional<School> findById(String id) {
        try {
            List<School> schools = jdbcTemplate.query(SELECT_BY_ID, schoolRowMapper, id);
            return schools.isEmpty() ? Optional.empty() : Optional.of(schools.get(0));
        } catch (Exception e) {
            log.error("Error finding school by ID {}: {}", id, e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public List<School> findAll() {
        try {
            return jdbcTemplate.query(SELECT_ALL, schoolRowMapper);
        } catch (Exception e) {
            log.error("Error finding all schools: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to find all schools", e);
        }
    }

    @Override
    public boolean deleteById(String id) {
        try {
            int rowsAffected = jdbcTemplate.update(DELETE_BY_ID, id);
            boolean deleted = rowsAffected > 0;
            if (deleted) {
                log.info("School deleted successfully with ID: {}", id);
            }
            return deleted;
        } catch (Exception e) {
            log.error("Error deleting school by ID {}: {}", id, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean existsById(String id) {
        try {
            Integer count = jdbcTemplate.queryForObject(EXISTS_BY_ID, Integer.class, id);
            return count != null && count > 0;
        } catch (Exception e) {
            log.error("Error checking if school exists by ID {}: {}", id, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public long count() {
        try {
            Long count = jdbcTemplate.queryForObject(COUNT_ALL, Long.class);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("Error counting schools: {}", e.getMessage(), e);
            return 0;
        }
    }

    @Override
    public List<School> findByName(String name) {
        try {
            return jdbcTemplate.query(SELECT_BY_NAME, schoolRowMapper, "%" + name + "%");
        } catch (Exception e) {
            log.error("Error finding schools by name {}: {}", name, e.getMessage(), e);
            throw new RuntimeException("Failed to find schools by name", e);
        }
    }

    @Override
    public List<School> findBySchoolType(SchoolType schoolType) {
        try {
            return jdbcTemplate.query(SELECT_BY_SCHOOL_TYPE, schoolRowMapper, schoolType.name());
        } catch (Exception e) {
            log.error("Error finding schools by type {}: {}", schoolType, e.getMessage(), e);
            throw new RuntimeException("Failed to find schools by type", e);
        }
    }

    @Override
    public List<School> findByPrincipalId(String principalId) {
        try {
            return jdbcTemplate.query(SELECT_BY_PRINCIPAL_ID, schoolRowMapper, principalId);
        } catch (Exception e) {
            log.error("Error finding schools by principal ID {}: {}", principalId, e.getMessage(), e);
            throw new RuntimeException("Failed to find schools by principal ID", e);
        }
    }

    @Override
    public List<School> findByCreatorId(String creatorId) {
        try {
            return jdbcTemplate.query(SELECT_BY_CREATOR_ID, schoolRowMapper, creatorId);
        } catch (Exception e) {
            log.error("Error finding schools by creator ID {}: {}", creatorId, e.getMessage(), e);
            throw new RuntimeException("Failed to find schools by creator ID", e);
        }
    }

    @Override
    public List<School> findByCity(String city) {
        try {
            return jdbcTemplate.query(SELECT_BY_CITY, schoolRowMapper, city);
        } catch (Exception e) {
            log.error("Error finding schools by city {}: {}", city, e.getMessage(), e);
            throw new RuntimeException("Failed to find schools by city", e);
        }
    }

    @Override
    public List<School> findByState(String state) {
        try {
            return jdbcTemplate.query(SELECT_BY_STATE, schoolRowMapper, state);
        } catch (Exception e) {
            log.error("Error finding schools by state {}: {}", state, e.getMessage(), e);
            throw new RuntimeException("Failed to find schools by state", e);
        }
    }

    @Override
    public List<School> findByAffiliated(boolean affiliated) {
        try {
            return jdbcTemplate.query(SELECT_BY_AFFILIATED, schoolRowMapper, affiliated);
        } catch (Exception e) {
            log.error("Error finding schools by affiliated status {}: {}", affiliated, e.getMessage(), e);
            throw new RuntimeException("Failed to find schools by affiliated status", e);
        }
    }

    @Override
    public boolean updatePrincipal(String schoolId, String principalId) {
        try {
            int rowsAffected = jdbcTemplate.update(UPDATE_PRINCIPAL, principalId, schoolId);
            boolean updated = rowsAffected > 0;
            if (updated) {
                log.info("Principal updated successfully for school ID: {}", schoolId);
            }
            return updated;
        } catch (Exception e) {
            log.error("Error updating principal for school ID {}: {}", schoolId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean addClassroomToSchool(String schoolId, String classroomId) {
        try {
            Optional<School> schoolOpt = findById(schoolId);
            if (schoolOpt.isPresent()) {
                School school = schoolOpt.get();
                List<String> classroomIds = school.getClassroomIds();
                if (classroomIds != null && !classroomIds.contains(classroomId)) {
                    classroomIds.add(classroomId);
                    String classroomIdsStr = String.join(",", classroomIds);
                    int rowsAffected = jdbcTemplate.update(UPDATE_CLASSROOM_IDS, classroomIdsStr, schoolId);
                    boolean updated = rowsAffected > 0;
                    if (updated) {
                        log.info("Classroom {} added to school {}", classroomId, schoolId);
                    }
                    return updated;
                }
            }
            return false;
        } catch (Exception e) {
            log.error("Error adding classroom {} to school {}: {}", classroomId, schoolId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean removeClassroomFromSchool(String schoolId, String classroomId) {
        try {
            Optional<School> schoolOpt = findById(schoolId);
            if (schoolOpt.isPresent()) {
                School school = schoolOpt.get();
                List<String> classroomIds = school.getClassroomIds();
                if (classroomIds != null && classroomIds.contains(classroomId)) {
                    classroomIds.remove(classroomId);
                    String classroomIdsStr = String.join(",", classroomIds);
                    int rowsAffected = jdbcTemplate.update(UPDATE_CLASSROOM_IDS, classroomIdsStr, schoolId);
                    boolean updated = rowsAffected > 0;
                    if (updated) {
                        log.info("Classroom {} removed from school {}", classroomId, schoolId);
                    }
                    return updated;
                }
            }
            return false;
        } catch (Exception e) {
            log.error("Error removing classroom {} from school {}: {}", classroomId, schoolId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean addMemberToSchool(String schoolId, String memberId) {
        try {
            Optional<School> schoolOpt = findById(schoolId);
            if (schoolOpt.isPresent()) {
                School school = schoolOpt.get();
                List<String> memberIds = school.getSchoolMemberIds();
                if (memberIds != null && !memberIds.contains(memberId)) {
                    memberIds.add(memberId);
                    String memberIdsStr = String.join(",", memberIds);
                    int rowsAffected = jdbcTemplate.update(UPDATE_MEMBER_IDS, memberIdsStr, schoolId);
                    boolean updated = rowsAffected > 0;
                    if (updated) {
                        log.info("Member {} added to school {}", memberId, schoolId);
                    }
                    return updated;
                }
            }
            return false;
        } catch (Exception e) {
            log.error("Error adding member {} to school {}: {}", memberId, schoolId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean removeMemberFromSchool(String schoolId, String memberId) {
        try {
            Optional<School> schoolOpt = findById(schoolId);
            if (schoolOpt.isPresent()) {
                School school = schoolOpt.get();
                List<String> memberIds = school.getSchoolMemberIds();
                if (memberIds != null && memberIds.contains(memberId)) {
                    memberIds.remove(memberId);
                    String memberIdsStr = String.join(",", memberIds);
                    int rowsAffected = jdbcTemplate.update(UPDATE_MEMBER_IDS, memberIdsStr, schoolId);
                    boolean updated = rowsAffected > 0;
                    if (updated) {
                        log.info("Member {} removed from school {}", memberId, schoolId);
                    }
                    return updated;
                }
            }
            return false;
        } catch (Exception e) {
            log.error("Error removing member {} from school {}: {}", memberId, schoolId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public List<String> getSchoolClassroomIds(String schoolId) {
        try {
            Optional<School> schoolOpt = findById(schoolId);
            return schoolOpt.map(School::getClassroomIds).orElse(List.of());
        } catch (Exception e) {
            log.error("Error getting classroom IDs for school {}: {}", schoolId, e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public List<String> getSchoolMemberIds(String schoolId) {
        try {
            Optional<School> schoolOpt = findById(schoolId);
            return schoolOpt.map(School::getSchoolMemberIds).orElse(List.of());
        } catch (Exception e) {
            log.error("Error getting member IDs for school {}: {}", schoolId, e.getMessage(), e);
            return List.of();
        }
    }
}
