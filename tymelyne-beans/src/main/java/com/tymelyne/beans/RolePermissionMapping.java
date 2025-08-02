package com.tymelyne.beans;

import com.tymelyne.beans.enums.Permission;
import com.tymelyne.beans.enums.UserRole;

import java.util.*;

/**
 * Utility class to map roles to their permissions
 */
public class RolePermissionMapping {

    private static final Map<UserRole, Set<Permission>> ROLE_PERMISSIONS = new HashMap<>();

    static {
        // Student permissions
        ROLE_PERMISSIONS.put(UserRole.STUDENT, Set.of(
                Permission.VIEW_COURSES,
                Permission.SUBMIT_ASSIGNMENTS,
                Permission.VIEW_GRADES,
                Permission.JOIN_CLASSES,
                Permission.VIEW_ATTENDANCE
        ));

        // Teacher permissions
        ROLE_PERMISSIONS.put(UserRole.TEACHER, Set.of(
                Permission.CREATE_COURSES,
                Permission.MANAGE_ASSIGNMENTS,
                Permission.GRADE_ASSIGNMENTS,
                Permission.TAKE_ATTENDANCE,
                Permission.VIEW_STUDENT_PROGRESS,
                Permission.MANAGE_CLASS_SCHEDULE,
                Permission.VIEW_COURSES
        ));

        // Principal permissions (includes most permissions)
        ROLE_PERMISSIONS.put(UserRole.PRINCIPAL, Set.of(
                Permission.MANAGE_TEACHERS,
                Permission.MANAGE_STUDENTS,
                Permission.VIEW_SCHOOL_REPORTS,
                Permission.MANAGE_CURRICULUM,
                Permission.APPROVE_COURSES,
                Permission.MANAGE_SCHOOL_SETTINGS,
                Permission.CREATE_COURSES,
                Permission.MANAGE_ASSIGNMENTS,
                Permission.GRADE_ASSIGNMENTS,
                Permission.TAKE_ATTENDANCE,
                Permission.VIEW_STUDENT_PROGRESS,
                Permission.MANAGE_CLASS_SCHEDULE,
                Permission.VIEW_COURSES
        ));

        // Alumni permissions
        ROLE_PERMISSIONS.put(UserRole.ALUMNI, Set.of(
                Permission.VIEW_ALUMNI_DIRECTORY,
                Permission.PARTICIPATE_EVENTS,
                Permission.MENTOR_STUDENTS,
                Permission.DONATE,
                Permission.VIEW_ALUMNI_NEWS
        ));
    }

    /**
     * Get permissions for a specific role
     * @param role the user role
     * @return set of permissions for the role
     */
    public static Set<Permission> getPermissionsForRole(UserRole role) {
        return ROLE_PERMISSIONS.getOrDefault(role, Collections.emptySet());
    }

    /**
     * Check if a role has a specific permission
     * @param role the user role
     * @param permission the permission to check
     * @return true if role has permission, false otherwise
     */
    public static boolean hasPermission(UserRole role, Permission permission) {
        return ROLE_PERMISSIONS.getOrDefault(role, Collections.emptySet()).contains(permission);
    }

    /**
     * Get all available roles
     * @return set of all user roles
     */
    public static Set<UserRole> getAllRoles() {
        return ROLE_PERMISSIONS.keySet();
    }

    /**
     * Get role capabilities summary
     * @param role the user role
     * @return map of capability categories and their permissions
     */
    public static Map<String, List<Permission>> getRoleCapabilities(UserRole role) {
        Set<Permission> permissions = getPermissionsForRole(role);
        Map<String, List<Permission>> capabilities = new HashMap<>();

        // Categorize permissions
        List<Permission> academicPermissions = new ArrayList<>();
        List<Permission> managementPermissions = new ArrayList<>();
        List<Permission> socialPermissions = new ArrayList<>();
        List<Permission> profilePermissions = new ArrayList<>();

        for (Permission permission : permissions) {
            switch (permission) {
                case VIEW_COURSES:
                case SUBMIT_ASSIGNMENTS:
                case VIEW_GRADES:
                case JOIN_CLASSES:
                case CREATE_COURSES:
                case MANAGE_ASSIGNMENTS:
                case GRADE_ASSIGNMENTS:
                case MANAGE_CURRICULUM:
                case APPROVE_COURSES:
                    academicPermissions.add(permission);
                    break;
                case MANAGE_TEACHERS:
                case MANAGE_STUDENTS:
                case VIEW_SCHOOL_REPORTS:
                case MANAGE_SCHOOL_SETTINGS:
                case TAKE_ATTENDANCE:
                case VIEW_STUDENT_PROGRESS:
                case MANAGE_CLASS_SCHEDULE:
                case VIEW_ATTENDANCE:
                    managementPermissions.add(permission);
                    break;
                case VIEW_ALUMNI_DIRECTORY:
                case PARTICIPATE_EVENTS:
                case MENTOR_STUDENTS:
                case DONATE:
                case VIEW_ALUMNI_NEWS:
                    socialPermissions.add(permission);
                    break;
            }
        }

        if (!academicPermissions.isEmpty()) capabilities.put("Academic", academicPermissions);
        if (!managementPermissions.isEmpty()) capabilities.put("Management", managementPermissions);
        if (!socialPermissions.isEmpty()) capabilities.put("Social", socialPermissions);

        return capabilities;
    }
}
