package com.tymelyne.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.tymelyne.beans.User;
import com.tymelyne.dtos.auth.UserAuthDto;
import com.tymelyne.dtos.users.UserDto;
import com.tymelyne.dtos.users.UserRegistrationDto;
import com.tymelyne.dtos.users.UserUpdateRequest;
import com.tymelyne.repository.mysql.UserRepository;
import com.tymelyne.transformer.UserTransformer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserManagementService {
    private final UserRepository userRepository;
    private final UserTransformer userTransformer;

    public UserDto registerUser(UserRegistrationDto userData) {
        validateUserRegistration(userData);
        User user = createNewUser(userData);
        authenticateUser(user);
        return userTransformer.entityToDto(user);
    }

    public void verifyUser(String userId) {
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("No such User found");
        } else {
            User user = userOptional.get();
            user.setVerified(true);
            userRepository.update(user);
        }
    }

    public UserDto loginUser(UserAuthDto loginRequest) {
        validateUserLoginRequest(loginRequest);
        Optional<User> userOptional = userRepository.findByEmail(loginRequest.getEmail());
        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("No such User found");
        } else {
            return userTransformer.entityToDto(userOptional.get());
        }
    }

    public UserDto updateProfile(String userId, UserUpdateRequest updateRequest) {
        validateUserUpdateRequest(updateRequest);
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("No such User found");
        } else {
            User user = userOptional.get();
            user = updateUser(updateRequest, user);
            userRepository.update(user);
            return userTransformer.entityToDto(userOptional.get());
        }
    }
    
    public void deactivateUser(String userId) {
        userRepository.deactivateUser(userId);
    }

    private void validateUserRegistration(UserRegistrationDto userRegistrationDto) {
        if (userRegistrationDto == null) {
            throw new IllegalArgumentException("userRegistrationDto is null");
        }
        //TODO : Validations on User creation
    }

    private User createNewUser(UserRegistrationDto userRegistrationDto) {
        User user = userTransformer.createUserFromRegistrationDto(userRegistrationDto);
        return userRepository.save(user);
    }

    private void authenticateUser(User userdto) {
        //TODO RISHABH: Send email to the registered user
    }

    private void validateUserLoginRequest(UserAuthDto loginRequest) {
        if (loginRequest == null) {
            throw new IllegalArgumentException("loginRequest is null");
        }
        //TODO : Validations on User login
    }

    private void validateUserUpdateRequest(UserUpdateRequest updateRequest) {
        if (updateRequest == null) {
            throw new IllegalArgumentException("updateRequest is null");
        }
        //TODO : Validations on User update
    }

    private User updateUser(UserUpdateRequest updateRequest, User user) {
        if(updateRequest != null && user != null) {
            //TODO : Update user
        }
        return user;
    }

}
