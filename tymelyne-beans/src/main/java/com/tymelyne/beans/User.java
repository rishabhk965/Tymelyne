package com.tymelyne.beans;

import java.util.List;

import com.tymelyne.beans.enums.UserRole;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * User entity representing a user in the Tymelyne system
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    private String id;
    @Indexed(unique = true)
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private boolean verified;
    private boolean isActive;
    private long createdAt;
    private long updatedAt;
    private Long lastLoginAt;
    private List<String> memberIds;
    private UserRole userRole = UserRole.STUDENT;
}
