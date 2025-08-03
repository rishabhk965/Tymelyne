package com.tymelyne.repository.mysql;

import com.tymelyne.beans.institutes.School;
import com.tymelyne.beans.enums.SchoolType;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for School entity MySQL operations
 */
public interface SchoolRepository extends BaseRepository<School, String> {
    
    /**
     * Find schools by name
     * @param name the school name
     * @return List of schools with matching name
     */
    List<School> findByName(String name);
    
    /**
     * Find schools by school type
     * @param schoolType the school type
     * @return List of schools with the specified type
     */
    List<School> findBySchoolType(SchoolType schoolType);
    
    /**
     * Find schools by principal ID
     * @param principalId the principal ID
     * @return List of schools managed by the principal
     */
    List<School> findByPrincipalId(String principalId);
    
    /**
     * Find schools by creator ID
     * @param creatorId the creator ID
     * @return List of schools created by the user
     */
    List<School> findByCreatorId(String creatorId);
    
    /**
     * Find schools by city
     * @param city the city name
     * @return List of schools in the specified city
     */
    List<School> findByCity(String city);
    
    /**
     * Find schools by state
     * @param state the state name
     * @return List of schools in the specified state
     */
    List<School> findByState(String state);
    
    /**
     * Find schools by affiliation status
     * @param affiliated the affiliation status
     * @return List of schools with the specified affiliation status
     */
    List<School> findByAffiliated(boolean affiliated);
    
    /**
     * Update principal for a school
     * @param schoolId the school ID
     * @param principalId the new principal ID
     * @return true if updated successfully
     */
    boolean updatePrincipal(String schoolId, String principalId);
    
    /**
     * Add classroom to school
     * @param schoolId the school ID
     * @param classroomId the classroom ID to add
     * @return true if added successfully
     */
    boolean addClassroomToSchool(String schoolId, String classroomId);
    
    /**
     * Remove classroom from school
     * @param schoolId the school ID
     * @param classroomId the classroom ID to remove
     * @return true if removed successfully
     */
    boolean removeClassroomFromSchool(String schoolId, String classroomId);
    
    /**
     * Add member to school
     * @param schoolId the school ID
     * @param memberId the member ID to add
     * @return true if added successfully
     */
    boolean addMemberToSchool(String schoolId, String memberId);
    
    /**
     * Remove member from school
     * @param schoolId the school ID
     * @param memberId the member ID to remove
     * @return true if removed successfully
     */
    boolean removeMemberFromSchool(String schoolId, String memberId);
    
    /**
     * Get school classroom IDs
     * @param schoolId the school ID
     * @return List of classroom IDs
     */
    List<String> getSchoolClassroomIds(String schoolId);
    
    /**
     * Get school member IDs
     * @param schoolId the school ID
     * @return List of member IDs
     */
    List<String> getSchoolMemberIds(String schoolId);
}
