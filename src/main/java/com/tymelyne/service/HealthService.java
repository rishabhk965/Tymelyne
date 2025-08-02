package com.tymelyne.service;

import com.tymelyne.dto.HealthResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.lang.management.ManagementFactory;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class HealthService {

    @Value("${spring.application.name:Tymelyne}")
    private String serviceName;

    @Value("${app.version:1.0.0}")
    private String serviceVersion;

    private final long startTime = ManagementFactory.getRuntimeMXBean().getStartTime();

    public HealthResponse getHealthStatus() {
        log.debug("Checking health status for service: {}", serviceName);
        
        Map<String, HealthResponse.HealthCheck> checks = new HashMap<>();
        
        // Application health check
        checks.put("application", performApplicationHealthCheck());
        
        // Memory health check
        checks.put("memory", performMemoryHealthCheck());
        
        // Disk space health check
        checks.put("diskSpace", performDiskSpaceHealthCheck());
        
        // Overall status determination
        String overallStatus = determineOverallStatus(checks);
        
        return HealthResponse.builder()
                .status(overallStatus)
                .timestamp(LocalDateTime.now())
                .service(serviceName)
                .version(serviceVersion)
                .uptime(getUptime())
                .checks(checks)
                .build();
    }

    private HealthResponse.HealthCheck performApplicationHealthCheck() {
        long startTime = System.currentTimeMillis();
        try {
            // Basic application health check - if we can execute this, the app is running
            long responseTime = System.currentTimeMillis() - startTime;
            return HealthResponse.HealthCheck.builder()
                    .status("UP")
                    .message("Application is running normally")
                    .responseTime(responseTime)
                    .build();
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            log.error("Application health check failed", e);
            return HealthResponse.HealthCheck.builder()
                    .status("DOWN")
                    .message("Application health check failed: " + e.getMessage())
                    .responseTime(responseTime)
                    .build();
        }
    }

    private HealthResponse.HealthCheck performMemoryHealthCheck() {
        long startTime = System.currentTimeMillis();
        try {
            Runtime runtime = Runtime.getRuntime();
            long maxMemory = runtime.maxMemory();
            long totalMemory = runtime.totalMemory();
            long freeMemory = runtime.freeMemory();
            long usedMemory = totalMemory - freeMemory;
            
            double memoryUsagePercentage = (double) usedMemory / maxMemory * 100;
            
            long responseTime = System.currentTimeMillis() - startTime;
            
            if (memoryUsagePercentage < 80) {
                return HealthResponse.HealthCheck.builder()
                        .status("UP")
                        .message(String.format("Memory usage: %.2f%% (%d MB / %d MB)", 
                                memoryUsagePercentage, 
                                usedMemory / (1024 * 1024), 
                                maxMemory / (1024 * 1024)))
                        .responseTime(responseTime)
                        .build();
            } else if (memoryUsagePercentage < 90) {
                return HealthResponse.HealthCheck.builder()
                        .status("WARNING")
                        .message(String.format("High memory usage: %.2f%% (%d MB / %d MB)", 
                                memoryUsagePercentage, 
                                usedMemory / (1024 * 1024), 
                                maxMemory / (1024 * 1024)))
                        .responseTime(responseTime)
                        .build();
            } else {
                return HealthResponse.HealthCheck.builder()
                        .status("DOWN")
                        .message(String.format("Critical memory usage: %.2f%% (%d MB / %d MB)", 
                                memoryUsagePercentage, 
                                usedMemory / (1024 * 1024), 
                                maxMemory / (1024 * 1024)))
                        .responseTime(responseTime)
                        .build();
            }
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            log.error("Memory health check failed", e);
            return HealthResponse.HealthCheck.builder()
                    .status("DOWN")
                    .message("Memory health check failed: " + e.getMessage())
                    .responseTime(responseTime)
                    .build();
        }
    }

    private HealthResponse.HealthCheck performDiskSpaceHealthCheck() {
        long startTime = System.currentTimeMillis();
        try {
            java.io.File root = new java.io.File("/");
            long totalSpace = root.getTotalSpace();
            long freeSpace = root.getFreeSpace();
            long usedSpace = totalSpace - freeSpace;
            
            double diskUsagePercentage = (double) usedSpace / totalSpace * 100;
            
            long responseTime = System.currentTimeMillis() - startTime;
            
            if (diskUsagePercentage < 80) {
                return HealthResponse.HealthCheck.builder()
                        .status("UP")
                        .message(String.format("Disk usage: %.2f%% (%d GB / %d GB)", 
                                diskUsagePercentage, 
                                usedSpace / (1024 * 1024 * 1024), 
                                totalSpace / (1024 * 1024 * 1024)))
                        .responseTime(responseTime)
                        .build();
            } else if (diskUsagePercentage < 90) {
                return HealthResponse.HealthCheck.builder()
                        .status("WARNING")
                        .message(String.format("High disk usage: %.2f%% (%d GB / %d GB)", 
                                diskUsagePercentage, 
                                usedSpace / (1024 * 1024 * 1024), 
                                totalSpace / (1024 * 1024 * 1024)))
                        .responseTime(responseTime)
                        .build();
            } else {
                return HealthResponse.HealthCheck.builder()
                        .status("DOWN")
                        .message(String.format("Critical disk usage: %.2f%% (%d GB / %d GB)", 
                                diskUsagePercentage, 
                                usedSpace / (1024 * 1024 * 1024), 
                                totalSpace / (1024 * 1024 * 1024)))
                        .responseTime(responseTime)
                        .build();
            }
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            log.error("Disk space health check failed", e);
            return HealthResponse.HealthCheck.builder()
                    .status("DOWN")
                    .message("Disk space health check failed: " + e.getMessage())
                    .responseTime(responseTime)
                    .build();
        }
    }

    private String determineOverallStatus(Map<String, HealthResponse.HealthCheck> checks) {
        boolean hasDown = checks.values().stream()
                .anyMatch(check -> "DOWN".equals(check.getStatus()));
        
        boolean hasWarning = checks.values().stream()
                .anyMatch(check -> "WARNING".equals(check.getStatus()));
        
        if (hasDown) {
            return "DOWN";
        } else if (hasWarning) {
            return "WARNING";
        } else {
            return "UP";
        }
    }

    private String getUptime() {
        long uptimeMillis = System.currentTimeMillis() - startTime;
        long days = TimeUnit.MILLISECONDS.toDays(uptimeMillis);
        long hours = TimeUnit.MILLISECONDS.toHours(uptimeMillis) % 24;
        long minutes = TimeUnit.MILLISECONDS.toMinutes(uptimeMillis) % 60;
        long seconds = TimeUnit.MILLISECONDS.toSeconds(uptimeMillis) % 60;
        
        if (days > 0) {
            return String.format("%dd %dh %dm %ds", days, hours, minutes, seconds);
        } else if (hours > 0) {
            return String.format("%dh %dm %ds", hours, minutes, seconds);
        } else if (minutes > 0) {
            return String.format("%dm %ds", minutes, seconds);
        } else {
            return String.format("%ds", seconds);
        }
    }
}
