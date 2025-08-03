package com.tymelyne.repository.mysql;

import com.tymelyne.beans.members.ClassroomMember;
import com.tymelyne.beans.enums.UserRole;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for ClassroomMember entity MySQL operations
 */
public interface ClassroomMemberRepository extends BaseRepository<ClassroomMember, String> {
    
    /**
     * Find classroom members by classroom ID
     * @param classroomId the classroom ID
     * @return List of classroom members
     */
    List<ClassroomMember> findByClassroomId(String classroomId);
    
    /**
     * Find classroom members by user ID
     * @param userId the user ID
     * @return List of classroom memberships for the user
     */
    List<ClassroomMember> findByUserId(String userId);
    
    /**
     * Find classroom member by user ID and classroom ID
     * @param userId the user ID
     * @param classroomId the classroom ID
     * @return Optional containing the classroom member if found
     */
    Optional<ClassroomMember> findByUserIdAndClassroomId(String userId, String classroomId);
    
    /**
     * Find classroom members by role
     * @param classroomId the classroom ID
     * @param role the user role
     * @return List of classroom members with the specified role
     */
    List<ClassroomMember> findByClassroomIdAndRole(String classroomId, UserRole role);
    
    /**
     * Find active classroom members
     * @param classroomId the classroom ID
     * @param inactive the inactive status (false for active members)
     * @return List of active classroom members
     */
    List<ClassroomMember> findByClassroomIdAndInactive(String classroomId, boolean inactive);
    
    /**
     * Check if user is member of classroom
     * @param userId the user ID
     * @param classroomId the classroom ID
     * @return true if user is member, false otherwise
     */
    boolean existsByUserIdAndClassroomId(String userId, String classroomId);
    
    /**
     * Update member role in classroom
     * @param memberId the member ID
     * @param role the new role
     * @return true if updated successfully
     */
    boolean updateMemberRole(String memberId, UserRole role);
    
    /**
     * Deactivate classroom member
     * @param memberId the member ID
     * @return true if deactivated successfully
     */
    boolean deactivateMember(String memberId);
    
    /**
     * Activate classroom member
     * @param memberId the member ID
     * @return true if activated successfully
     */
    boolean activateMember(String memberId);
    
    /**
     * Delete classroom member by user ID and classroom ID
     * @param userId the user ID
     * @param classroomId the classroom ID
     * @return true if deleted successfully
     */
    boolean deleteByUserIdAndClassroomId(String userId, String classroomId);
    
    /**
     * Count active members in classroom
     * @param classroomId the classroom ID
     * @return count of active members
     */
    long countActiveMembers(String classroomId);
    
    /**
     * Count members by role in classroom
     * @param classroomId the classroom ID
     * @param role the user role
     * @return count of members with the specified role
     */
    long countByClassroomIdAndRole(String classroomId, UserRole role);
}
