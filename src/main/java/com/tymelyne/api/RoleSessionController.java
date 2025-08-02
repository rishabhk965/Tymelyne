package com.tymelyne.api;

import com.tymelyne.beans.enums.Permission;
import com.tymelyne.beans.RolePermissionMapping;
import com.tymelyne.beans.enums.UserRole;
import com.tymelyne.dtos.RoleSessionRequestDto;
import com.tymelyne.dtos.RoleSessionResponseDto;
import com.tymelyne.dtos.UserRoleHistoryDto;
import com.tymelyne.auth.service.AuthService;
import com.tymelyne.auth.service.JwtService;
import com.tymelyne.service.RoleSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * REST controller for role session management
 */
@RestController
@RequestMapping("/api/roles")
@Validated
public class RoleSessionController {

    private final RoleSessionService roleSessionService;
    private final JwtService jwtService;
    private final AuthService authService;

    @Autowired
    public RoleSessionController(RoleSessionService roleSessionService,
                                JwtService jwtService,
                                AuthService authService) {
        this.roleSessionService = roleSessionService;
        this.jwtService = jwtService;
        this.authService = authService;
    }

    /**
     * Select and start a role session
     * @param roleSessionRequest the role selection request
     * @param request the HTTP request
     * @return role session response with permissions and new token
     */
    @PostMapping("/select")
    public ResponseEntity<Map<String, Object>> selectRole(
            @Valid @RequestBody RoleSessionRequestDto roleSessionRequest,
            HttpServletRequest request) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Extract token from Authorization header
            String token = extractTokenFromRequest(request);
            if (token == null) {
                response.put("success", false);
                response.put("message", "Authorization token is required");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            // Validate token and extract user info
            if (!authService.validateToken(token)) {
                response.put("success", false);
                response.put("message", "Invalid or expired token");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            String userId = jwtService.extractUserId(token);
            String email = jwtService.extractUsername(token);

            // Start role session
            RoleSessionResponseDto roleSessionResponse = roleSessionService.startRoleSession(
                    userId, email, roleSessionRequest);

            response.put("success", true);
            response.put("message", roleSessionResponse.getMessage());
            response.put("data", roleSessionResponse);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Role selection failed. Please try again.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get user's role history
     * @param request the HTTP request
     * @return user's role history
     */
    @GetMapping("/history")
    public ResponseEntity<Map<String, Object>> getRoleHistory(HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String token = extractTokenFromRequest(request);
            if (token == null || !authService.validateToken(token)) {
                response.put("success", false);
                response.put("message", "Invalid or expired token");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            String userId = jwtService.extractUserId(token);
            List<UserRoleHistoryDto> roleHistory = roleSessionService.getUserRoleHistory(userId);

            response.put("success", true);
            response.put("message", "Role history retrieved successfully");
            response.put("roleHistory", roleHistory);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve role history");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get available roles and their permissions
     * @return available roles with permissions
     */
    @GetMapping("/available")
    public ResponseEntity<Map<String, Object>> getAvailableRoles() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Map<UserRole, Map<String, Object>> rolesInfo = new HashMap<>();
            
            for (UserRole role : UserRole.values()) {
                Map<String, Object> roleInfo = new HashMap<>();
                roleInfo.put("displayName", role.getDisplayName());
                roleInfo.put("permissions", RolePermissionMapping.getPermissionsForRole(role));
                roleInfo.put("capabilities", RolePermissionMapping.getRoleCapabilities(role));
                rolesInfo.put(role, roleInfo);
            }

            response.put("success", true);
            response.put("message", "Available roles retrieved successfully");
            response.put("roles", rolesInfo);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve available roles");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get permissions for a specific role
     * @param role the role to get permissions for
     * @return permissions for the role
     */
    @GetMapping("/{role}/permissions")
    public ResponseEntity<Map<String, Object>> getRolePermissions(@PathVariable UserRole role) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Set<Permission> permissions = RolePermissionMapping.getPermissionsForRole(role);
            Map<String, List<Permission>> capabilities = RolePermissionMapping.getRoleCapabilities(role);

            response.put("success", true);
            response.put("message", "Role permissions retrieved successfully");
            response.put("role", role);
            response.put("permissions", permissions);
            response.put("capabilities", capabilities);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve role permissions");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * End current role session (logout from role)
     * @param request the HTTP request
     * @return logout response
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logoutFromRole(HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String token = extractTokenFromRequest(request);
            if (token == null || !authService.validateToken(token)) {
                response.put("success", false);
                response.put("message", "Invalid or expired token");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            String userId = jwtService.extractUserId(token);
            roleSessionService.endCurrentSession(userId);

            response.put("success", true);
            response.put("message", "Role session ended successfully. You can select a new role.");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to end role session");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Update role data
     * @param dataKey the data key
     * @param dataValue the data value
     * @param request the HTTP request
     * @return update response
     */
    @PutMapping("/data/{dataKey}")
    public ResponseEntity<Map<String, Object>> updateRoleData(
            @PathVariable String dataKey,
            @RequestBody Object dataValue,
            HttpServletRequest request) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            String token = extractTokenFromRequest(request);
            if (token == null || !authService.validateToken(token)) {
                response.put("success", false);
                response.put("message", "Invalid or expired token");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            String userId = jwtService.extractUserId(token);
            String roleStr = jwtService.extractRole(token);
            
            if (roleStr == null) {
                response.put("success", false);
                response.put("message", "No active role session found");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            UserRole role = UserRole.valueOf(roleStr);
            roleSessionService.updateRoleData(userId, role, dataKey, dataValue);

            response.put("success", true);
            response.put("message", "Role data updated successfully");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to update role data");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Extract JWT token from Authorization header
     * @param request the HTTP request
     * @return JWT token or null if not found
     */
    private String extractTokenFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
}
