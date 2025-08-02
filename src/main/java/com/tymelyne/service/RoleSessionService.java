package com.tymelyne.service;

import com.tymelyne.beans.*;
import com.tymelyne.beans.enums.Permission;
import com.tymelyne.beans.enums.UserRole;
import com.tymelyne.dtos.RoleSessionRequestDto;
import com.tymelyne.dtos.RoleSessionResponseDto;
import com.tymelyne.dtos.UserRoleHistoryDto;
import com.tymelyne.repository.UserRoleSessionRepository;
import com.tymelyne.auth.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing user role sessions
 */
@Service
public class RoleSessionService {

    private final UserRoleSessionRepository roleSessionRepository;
    private final JwtService jwtService;

    @Autowired
    public RoleSessionService(UserRoleSessionRepository roleSessionRepository,
                             JwtService jwtService) {
        this.roleSessionRepository = roleSessionRepository;
        this.jwtService = jwtService;
    }

    /**
     * Start a role session for a user
     * @param userId the user ID
     * @param email the user email
     * @param roleSessionRequest the role selection request
     * @return role session response with permissions and token
     */
    @Transactional
    public RoleSessionResponseDto startRoleSession(String userId, String email, RoleSessionRequestDto roleSessionRequest) {
        UserRole selectedRole = roleSessionRequest.getRole();

        // End any current active session
        endCurrentSession(userId);

        // Find or create role session
        Optional<UserRoleSession> existingSessionOpt = roleSessionRepository.findByUserIdAndRole(userId, selectedRole);
        
        UserRoleSession roleSession;
        boolean isNewRole = false;

        if (existingSessionOpt.isPresent()) {
            // Existing role - continue from where they left off
            roleSession = existingSessionOpt.get();
            roleSession.startNewSession();
        } else {
            // New role - create fresh session
            roleSession = UserRoleSession.builder()
                    .userId(userId)
                    .role(selectedRole)
                    .isCurrentSession(true)
                    .firstAccessedAt(LocalDateTime.now())
                    .lastAccessedAt(LocalDateTime.now())
                    .sessionCount(1)
                    .totalTimeSpentMinutes(0)
                    .roleData(initializeRoleData(selectedRole))
                    .progressData(initializeProgressData(selectedRole))
                    .roleSettings(initializeRoleSettings(selectedRole))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            isNewRole = true;
        }

        // Save the session
        UserRoleSession savedSession = roleSessionRepository.save(roleSession);

        // Generate new JWT token with role information
        String token = jwtService.generateTokenWithRole(userId, email, selectedRole);

        // Get permissions and capabilities for the role
        Set<Permission> permissions = RolePermissionMapping.getPermissionsForRole(selectedRole);
        Map<String, List<Permission>> capabilities = RolePermissionMapping.getRoleCapabilities(selectedRole);

        return RoleSessionResponseDto.builder()
                .sessionId(savedSession.getId())
                .userId(userId)
                .role(selectedRole)
                .permissions(permissions)
                .capabilities(capabilities)
                .isNewRole(isNewRole)
                .sessionCount(savedSession.getSessionCount())
                .totalTimeSpentMinutes(savedSession.getTotalTimeSpentMinutes())
                .lastAccessedAt(savedSession.getLastAccessedAt())
                .roleData(savedSession.getRoleData())
                .progressData(savedSession.getProgressData())
                .token(token)
                .message(isNewRole ? 
                    "Welcome to your new role as " + selectedRole.getDisplayName() + "!" :
                    "Welcome back! Continuing your " + selectedRole.getDisplayName() + " session.")
                .build();
    }

    /**
     * End current active session for a user
     * @param userId the user ID
     */
    @Transactional
    public void endCurrentSession(String userId) {
        Optional<UserRoleSession> currentSessionOpt = roleSessionRepository.findByUserIdAndIsCurrentSession(userId, true);
        if (currentSessionOpt.isPresent()) {
            UserRoleSession currentSession = currentSessionOpt.get();
            currentSession.endSession();
            roleSessionRepository.save(currentSession);
        }
    }

    /**
     * Get user's role history
     * @param userId the user ID
     * @return list of role history
     */
    public List<UserRoleHistoryDto> getUserRoleHistory(String userId) {
        List<UserRoleSession> sessions = roleSessionRepository.findByUserIdOrderByLastAccessedAtDesc(userId);
        
        return sessions.stream()
                .map(session -> UserRoleHistoryDto.builder()
                        .role(session.getRole())
                        .sessionCount(session.getSessionCount())
                        .totalTimeSpentMinutes(session.getTotalTimeSpentMinutes())
                        .firstAccessedAt(session.getFirstAccessedAt())
                        .lastAccessedAt(session.getLastAccessedAt())
                        .hasData(hasRoleData(session))
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * Update role data for current session
     * @param userId the user ID
     * @param role the role
     * @param dataKey the data key
     * @param dataValue the data value
     */
    @Transactional
    public void updateRoleData(String userId, UserRole role, String dataKey, Object dataValue) {
        Optional<UserRoleSession> sessionOpt = roleSessionRepository.findByUserIdAndRole(userId, role);
        if (sessionOpt.isPresent()) {
            UserRoleSession session = sessionOpt.get();
            if (session.getRoleData() == null) {
                session.setRoleData(new HashMap<>());
            }
            session.getRoleData().put(dataKey, dataValue);
            session.preUpdate();
            roleSessionRepository.save(session);
        }
    }

    /**
     * Update progress data for current session
     * @param userId the user ID
     * @param role the role
     * @param progressKey the progress key
     * @param progressValue the progress value
     */
    @Transactional
    public void updateProgressData(String userId, UserRole role, String progressKey, Object progressValue) {
        Optional<UserRoleSession> sessionOpt = roleSessionRepository.findByUserIdAndRole(userId, role);
        if (sessionOpt.isPresent()) {
            UserRoleSession session = sessionOpt.get();
            if (session.getProgressData() == null) {
                session.setProgressData(new HashMap<>());
            }
            session.getProgressData().put(progressKey, progressValue);
            session.preUpdate();
            roleSessionRepository.save(session);
        }
    }

    /**
     * Get current active role session
     * @param userId the user ID
     * @return Optional containing current role session
     */
    public Optional<UserRoleSession> getCurrentRoleSession(String userId) {
        return roleSessionRepository.findByUserIdAndIsCurrentSession(userId, true);
    }

    /**
     * Initialize role-specific data for new role sessions
     */
    private Map<String, Object> initializeRoleData(UserRole role) {
        Map<String, Object> roleData = new HashMap<>();
        
        switch (role) {
            case STUDENT:
                roleData.put("enrolledCourses", new ArrayList<>());
                roleData.put("completedAssignments", new ArrayList<>());
                roleData.put("currentGPA", 0.0);
                break;
            case TEACHER:
                roleData.put("teachingCourses", new ArrayList<>());
                roleData.put("createdAssignments", new ArrayList<>());
                roleData.put("studentsCount", 0);
                break;
            case PRINCIPAL:
                roleData.put("managedTeachers", new ArrayList<>());
                roleData.put("schoolReports", new ArrayList<>());
                roleData.put("approvedCourses", new ArrayList<>());
                break;
            case ALUMNI:
                roleData.put("graduationYear", null);
                roleData.put("mentorshipPrograms", new ArrayList<>());
                roleData.put("eventsAttended", new ArrayList<>());
                break;
        }
        
        return roleData;
    }

    /**
     * Initialize progress data for new role sessions
     */
    private Map<String, Object> initializeProgressData(UserRole role) {
        Map<String, Object> progressData = new HashMap<>();
        
        switch (role) {
            case STUDENT:
                progressData.put("coursesCompleted", 0);
                progressData.put("assignmentsSubmitted", 0);
                progressData.put("attendancePercentage", 0.0);
                break;
            case TEACHER:
                progressData.put("coursesCreated", 0);
                progressData.put("assignmentsGraded", 0);
                progressData.put("studentsHelped", 0);
                break;
            case PRINCIPAL:
                progressData.put("reportsGenerated", 0);
                progressData.put("teachersManaged", 0);
                progressData.put("coursesApproved", 0);
                break;
            case ALUMNI:
                progressData.put("eventsParticipated", 0);
                progressData.put("studentsmentored", 0);
                progressData.put("donationsMade", 0);
                break;
        }
        
        return progressData;
    }

    /**
     * Initialize role settings for new role sessions
     */
    private Map<String, Object> initializeRoleSettings(UserRole role) {
        Map<String, Object> settings = new HashMap<>();
        settings.put("theme", "default");
        settings.put("notifications", true);
        settings.put("language", "en");
        return settings;
    }

    /**
     * Check if role session has any data
     */
    private boolean hasRoleData(UserRoleSession session) {
        return (session.getRoleData() != null && !session.getRoleData().isEmpty()) ||
               (session.getProgressData() != null && !session.getProgressData().isEmpty()) ||
               session.getSessionCount() > 1;
    }
}
