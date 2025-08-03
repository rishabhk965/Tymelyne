package com.tymelyne.repository.mysql;

import com.tymelyne.beans.batches.Classroom;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Classroom entity MySQL operations
 */
public interface ClassroomRepository extends BaseRepository<Classroom, String> {
    
    /**
     * Find classrooms by school ID
     * @param schoolId the school ID
     * @return List of classrooms in the school
     */
    List<Classroom> findBySchoolId(String schoolId);
    
    /**
     * Find classroom by grade and section in a school
     * @param schoolId the school ID
     * @param grade the grade
     * @param section the section
     * @return Optional containing the classroom if found
     */
    Optional<Classroom> findBySchoolIdAndGradeAndSection(String schoolId, String grade, String section);
    
    /**
     * Find classrooms by grade
     * @param grade the grade
     * @return List of classrooms with the specified grade
     */
    List<Classroom> findByGrade(String grade);
    
    /**
     * Find classrooms by creator ID
     * @param creatorId the creator ID
     * @return List of classrooms created by the user
     */
    List<Classroom> findByCreatorId(String creatorId);
    
    /**
     * Update students count for a classroom
     * @param classroomId the classroom ID
     * @param studentsCount the new students count
     * @return true if updated successfully
     */
    boolean updateStudentsCount(String classroomId, Long studentsCount);
    
    /**
     * Add member to classroom
     * @param classroomId the classroom ID
     * @param memberId the member ID to add
     * @return true if added successfully
     */
    boolean addMemberToClassroom(String classroomId, String memberId);
    
    /**
     * Remove member from classroom
     * @param classroomId the classroom ID
     * @param memberId the member ID to remove
     * @return true if removed successfully
     */
    boolean removeMemberFromClassroom(String classroomId, String memberId);
    
    /**
     * Get classroom member IDs
     * @param classroomId the classroom ID
     * @return List of member IDs
     */
    List<String> getClassroomMemberIds(String classroomId);
    
    /**
     * Check if classroom exists in school with grade and section
     * @param schoolId the school ID
     * @param grade the grade
     * @param section the section
     * @return true if exists, false otherwise
     */
    boolean existsBySchoolIdAndGradeAndSection(String schoolId, String grade, String section);
}
