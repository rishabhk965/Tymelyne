package com.tymelyne.repository.mysql;

import com.tymelyne.beans.members.SchoolMember;
import com.tymelyne.beans.enums.UserRole;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for SchoolMember entity MySQL operations
 */
public interface SchoolMemberRepository extends BaseRepository<SchoolMember, String> {
    
    /**
     * Find school members by school ID
     * @param schoolId the school ID
     * @return List of school members
     */
    List<SchoolMember> findBySchoolId(String schoolId);
    
    /**
     * Find school members by user ID
     * @param userId the user ID
     * @return List of school memberships for the user
     */
    List<SchoolMember> findByUserId(String userId);
    
    /**
     * Find school member by user ID and school ID
     * @param userId the user ID
     * @param schoolId the school ID
     * @return Optional containing the school member if found
     */
    Optional<SchoolMember> findByUserIdAndSchoolId(String userId, String schoolId);
    
    /**
     * Find school members by role
     * @param schoolId the school ID
     * @param role the user role
     * @return List of school members with the specified role
     */
    List<SchoolMember> findBySchoolIdAndRole(String schoolId, UserRole role);
    
    /**
     * Find active school members
     * @param schoolId the school ID
     * @param inactive the inactive status (false for active members)
     * @return List of active school members
     */
    List<SchoolMember> findBySchoolIdAndInactive(String schoolId, boolean inactive);
    
    /**
     * Check if user is member of school
     * @param userId the user ID
     * @param schoolId the school ID
     * @return true if user is member, false otherwise
     */
    boolean existsByUserIdAndSchoolId(String userId, String schoolId);
    
    /**
     * Update member role in school
     * @param memberId the member ID
     * @param role the new role
     * @return true if updated successfully
     */
    boolean updateMemberRole(String memberId, UserRole role);
    
    /**
     * Deactivate school member
     * @param memberId the member ID
     * @return true if deactivated successfully
     */
    boolean deactivateMember(String memberId);
    
    /**
     * Activate school member
     * @param memberId the member ID
     * @return true if activated successfully
     */
    boolean activateMember(String memberId);
    
    /**
     * Delete school member by user ID and school ID
     * @param userId the user ID
     * @param schoolId the school ID
     * @return true if deleted successfully
     */
    boolean deleteByUserIdAndSchoolId(String userId, String schoolId);
    
    /**
     * Count active members in school
     * @param schoolId the school ID
     * @return count of active members
     */
    long countActiveMembers(String schoolId);
    
    /**
     * Count members by role in school
     * @param schoolId the school ID
     * @param role the user role
     * @return count of members with the specified role
     */
    long countBySchoolIdAndRole(String schoolId, UserRole role);
}
