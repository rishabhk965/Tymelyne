package com.tymelyne.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HealthResponse {
    
    @JsonProperty("status")
    private String status;
    
    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
    
    @JsonProperty("service")
    private String service;
    
    @JsonProperty("version")
    private String version;
    
    @JsonProperty("uptime")
    private String uptime;
    
    @JsonProperty("checks")
    private Map<String, HealthCheck> checks;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HealthCheck {
        
        @JsonProperty("status")
        private String status;
        
        @JsonProperty("message")
        private String message;
        
        @JsonProperty("responseTime")
        private Long responseTime;
    }
}
