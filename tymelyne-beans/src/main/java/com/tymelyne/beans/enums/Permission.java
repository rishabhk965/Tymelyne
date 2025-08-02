package com.tymelyne.beans.enums;

/**
 * Enum representing different permissions in the Tymelyne system
 */
public enum Permission {
    // Student permissions
    VIEW_COURSES(UserRole.STUDENT, "View Courses"),
    SUBMIT_ASSIGNMENTS(UserRole.STUDENT, "Submit Assignments"),
    VIEW_GRADES(UserRole.STUDENT, "View Grades"),
    JOIN_CLASSES(UserRole.STUDENT, "Join Classes"),
    VIEW_ATTENDANCE(UserRole.STUDENT, "View Attendance"),
    
    // Teacher permissions
    CREATE_COURSES(UserRole.TEACHER, "Create Courses"),
    MANAGE_ASSIGNMENTS(UserRole.TEACHER, "Manage Assignments"),
    GRADE_ASSIGNMENTS(UserRole.TEACHER, "Grade Assignments"),
    TAKE_ATTENDANCE(UserRole.TEACHER, "Take Attendance"),
    VIEW_STUDENT_PROGRESS(UserRole.TEACHER, "View Student Progress"),
    MANAGE_CLASS_SCHEDULE(UserRole.TEACHER, "Manage Class Schedule"),
    
    // Principal permissions
    MANAGE_TEACHERS(UserRole.PRINCIPAL, "Manage Teachers"),
    MANAGE_STUDENTS(UserRole.PRINCIPAL, "Manage Students"),
    VIEW_SCHOOL_REPORTS(UserRole.PRINCIPAL, "View School Reports"),
    MANAGE_CURRICULUM(UserRole.PRINCIPAL, "Manage Curriculum"),
    APPROVE_COURSES(UserRole.PRINCIPAL, "Approve Courses"),
    MANAGE_SCHOOL_SETTINGS(UserRole.PRINCIPAL, "Manage School Settings"),
    
    // Alumni permissions
    VIEW_ALUMNI_DIRECTORY(UserRole.ALUMNI, "View Alumni Directory"),
    PARTICIPATE_EVENTS(UserRole.ALUMNI, "Participate in Events"),
    MENTOR_STUDENTS(UserRole.ALUMNI, "Mentor Students"),
    DONATE(UserRole.ALUMNI, "Make Donations"),
    VIEW_ALUMNI_NEWS(UserRole.ALUMNI, "View Alumni News");

    private final UserRole role;
    private final String displayName;

    Permission(UserRole role, String displayName) {
        this.role = role;
        this.displayName = displayName;
    }

    public UserRole getRole(Permission permission) {
        return permission.role;
    }

    public String getDisplayName(Permission permission) {
        return permission.displayName;
    }
}
