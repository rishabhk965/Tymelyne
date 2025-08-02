package com.tymelyne.auth.controller;

import com.tymelyne.auth.dtos.AuthResponseDto;
import com.tymelyne.auth.dtos.UserLoginRequestDto;
import com.tymelyne.auth.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * REST controller for authentication operations
 */
@RestController
@RequestMapping("/api/auth")
@Validated
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * User login
     * @param loginDto the login request
     * @return authentication response with JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @Valid @RequestBody UserLoginRequestDto loginDto) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            AuthResponseDto authResponse = authService.login(loginDto);
            
            response.put("success", true);
            response.put("message", "Login successful");
            response.put("data", authResponse);
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            
        } catch (Exception e) {
            logger.error("Login failed for email: {}", loginDto.getEmail(), e);
            response.put("success", false);
            response.put("message", "Login failed. Please try again.");
            response.put("error", e.getMessage()); // Add actual error for debugging
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Validate JWT token
     * @param token the JWT token
     * @return validation result
     */
    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateToken(@RequestParam String token) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean isValid = authService.validateToken(token);
            
            response.put("success", true);
            response.put("valid", isValid);
            response.put("message", isValid ? "Token is valid" : "Token is invalid");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("valid", false);
            response.put("message", "Token validation failed");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Logout (client-side token invalidation)
     * @return logout response
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout() {
        Map<String, Object> response = new HashMap<>();
        
        response.put("success", true);
        response.put("message", "Logout successful. Please remove the token from client storage.");
        
        return ResponseEntity.ok(response);
    }
}
