package com.tymelyne.service;

import com.tymelyne.beans.User;
import com.tymelyne.dtos.UserDto;
import com.tymelyne.dtos.UserRegistrationDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserManagementService {

    public UserDto registerUser(UserRegistrationDto userData) {
        validateUserRegistration(userData);
        UserDto user = createNewUser(userData);
        authenticateUser(user);
        return user;
    }

    public void authenticateUser(UserDto userdto) {

    }
    public User updateProfile(String userId, ProfileData profileData) {

    }
    public Timeline getUserTimeline(String userId) {

    }
    public List<User> searchUsers(SearchCriteria criteria) {

    }
    public void deactivateUser(String userId) {

    }

    private void validateUserRegistration(UserRegistrationDto userRegistrationDto) {
        if (userRegistrationDto == null) {
            throw new IllegalArgumentException("userRegistrationDto is null");
        }
        //TODO : Validations on User creation
    }

    private UserDto createNewUser(UserRegistrationDto userRegistrationDto) {
    }
}
