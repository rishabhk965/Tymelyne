package com.tymelyne.configuration;

import com.tymelyne.dto.HealthResponse;
import com.tymelyne.service.HealthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/tymelyne/p")
@RequiredArgsConstructor
public class HealthController {

    private final HealthService healthService;

    @GetMapping("/health")
    public ResponseEntity<HealthResponse> getHealth() {
        log.info("Health check endpoint called");
        
        try {
            HealthResponse healthResponse = healthService.getHealthStatus();
            
            // Determine HTTP status based on health status
            HttpStatus httpStatus;
            switch (healthResponse.getStatus()) {
                case "UP":
                    httpStatus = HttpStatus.OK;
                    break;
                case "WARNING":
                    httpStatus = HttpStatus.OK; // Still return 200 for warnings
                    break;
                case "DOWN":
                    httpStatus = HttpStatus.SERVICE_UNAVAILABLE;
                    break;
                default:
                    httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
                    break;
            }
            
            log.info("Health check completed with status: {}", healthResponse.getStatus());
            return ResponseEntity.status(httpStatus).body(healthResponse);
            
        } catch (Exception e) {
            log.error("Error occurred during health check", e);
            
            HealthResponse errorResponse = HealthResponse.builder()
                    .status("DOWN")
                    .timestamp(java.time.LocalDateTime.now())
                    .service("Tymelyne")
                    .version("Unknown")
                    .uptime("Unknown")
                    .checks(java.util.Collections.singletonMap("error", 
                            HealthResponse.HealthCheck.builder()
                                    .status("DOWN")
                                    .message("Health check failed: " + e.getMessage())
                                    .responseTime(0L)
                                    .build()))
                    .build();
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
