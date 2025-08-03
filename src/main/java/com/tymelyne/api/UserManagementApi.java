package com.tymelyne.api;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.tymelyne.dtos.auth.UserAuthDto;
import com.tymelyne.dtos.users.UserDto;
import com.tymelyne.dtos.users.UserRegistrationDto;
import com.tymelyne.dtos.users.UserUpdateRequest;
import com.tymelyne.service.UserManagementService;

@RequestMapping("/v1/user")
public class UserManagementApi {
    private UserManagementService userManagementService;

    @PostMapping("/register")
    public UserDto registerUser(@RequestBody UserRegistrationDto userRegistrationDto) {
        return userManagementService.registerUser(userRegistrationDto);
    }

    @PostMapping("/verify/{userId}")
    public String verifyUser(@RequestParam("userId") String userId) {
        userManagementService.verifyUser(userId);
        return "User verified";
    }

    @PostMapping("/login")
    public UserDto loginUser(@RequestBody UserAuthDto loginRequest) {
        return userManagementService.loginUser(loginRequest);
    }

    @PostMapping("/update/{userId}")
    public UserDto updateProfile(@RequestParam("userId") String userId, @RequestBody UserUpdateRequest updateRequest) {
        return userManagementService.updateProfile(userId, updateRequest);
    }

    // POST   /api/v1/users/register
    // POST   /api/v1/users/login
    // GET    /api/v1/users/{userId}
    // PUT    /api/v1/users/{userId}
    // GET    /api/v1/users/{userId}/timeline
    // GET    /api/v1/users/search?q={query}
}
