package com.tymelyne.auth.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

/**
 * Configuration class for the Tymelyne authentication module
 */
@Configuration
@ComponentScan(basePackages = "com.tymelyne.auth")
@EnableMongoRepositories(basePackages = "com.tymelyne.auth.repository")
public class AuthModuleConfig {
}
