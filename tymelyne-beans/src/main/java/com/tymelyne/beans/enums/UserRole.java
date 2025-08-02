package com.tymelyne.beans.enums;

import lombok.Getter;

/**
 * Enum representing different user roles in the Tymelyne system
 */
@Getter
public enum UserRole {
    TEACHER("Teacher"),
    PRINCIPAL("Principal"),
    STUDENT("Student"),
    ALUMNI("Alumni");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public static String stringValueOf(UserRole role) {
        return role.name();
    }

    @Override
    public String toString() {
        return displayName;
    }
}
