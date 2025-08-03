package com.tymelyne.factory;

import com.tymelyne.beans.User;
import com.tymelyne.beans.enums.UserRole;
import com.tymelyne.beans.users.Alumni;
import com.tymelyne.beans.users.Principal;
import com.tymelyne.beans.users.Student;
import com.tymelyne.beans.users.Teacher;
import com.tymelyne.dtos.users.UserRegistrationDto;

import org.springframework.stereotype.Component;

/**
 * Factory class for creating different types of users
 * Implements Factory Pattern for user creation
 */
@Component
public class UserFactory {

    /**
     * Creates a user based on the specified user role
     * 
     * @param userRegistrationDto the registration data
     * @return the created user instance
     * @throws IllegalArgumentException if user role is invalid
     */
    public User createUser(UserRegistrationDto userRegistrationDto) {
        UserRole userRole = userRegistrationDto.getUserRole();
        if (userRole == null) {
            userRole = UserRole.STUDENT; // Default to STUDENT
        }

        String email = userRegistrationDto.getEmail().toLowerCase().trim();
        String name = userRegistrationDto.getName().trim();
        String phoneNumber = userRegistrationDto.getPhoneNumber().trim();

        switch (userRole) {
            case STUDENT:
                return new Student(email, name, phoneNumber);
                
            case TEACHER:
                return new Teacher(email, name, phoneNumber);
                
            case ALUMNI:
                return new Alumni(email, name, phoneNumber);
                
            case PRINCIPAL:
                return new Principal(email, name, phoneNumber);
                
            default:
                throw new IllegalArgumentException("Invalid user role: " + userRole);
        }
    }

    /**
     * Creates a user with specific role and basic information
     * 
     * @param userRole the role of the user
     * @param email the email address
     * @param name the full name
     * @param phoneNumber the phone number
     * @return the created user instance
     */
    public User createUser(UserRole userRole, String email, String name, String phoneNumber) {
        if (userRole == null) {
            userRole = UserRole.STUDENT; // Default to STUDENT
        }

        email = email.toLowerCase().trim();
        name = name.trim();
        phoneNumber = phoneNumber.trim();

        switch (userRole) {
            case STUDENT:
                return new Student(email, name, phoneNumber);
                
            case TEACHER:
                return new Teacher(email, name, phoneNumber);
                
            case ALUMNI:
                return new Alumni(email, name, phoneNumber);
                
            case PRINCIPAL:
                return new Principal(email, name, phoneNumber);
                
            default:
                throw new IllegalArgumentException("Invalid user role: " + userRole);
        }
    }

    /**
     * Validates if the user role is supported
     * 
     * @param userRole the user role to validate
     * @return true if supported, false otherwise
     */
    public boolean isValidUserRole(UserRole userRole) {
        return userRole == UserRole.STUDENT || 
               userRole == UserRole.TEACHER || 
               userRole == UserRole.ALUMNI || 
               userRole == UserRole.PRINCIPAL;
    }

    /**
     * Gets the default user role for new registrations
     * 
     * @return the default user role (STUDENT)
     */
    public UserRole getDefaultUserRole() {
        return UserRole.STUDENT;
    }
}
