package com.tymelyne.configuration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

@ComponentScan(
        basePackages = {"com.tymelyne"},
        excludeFilters = {
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com\\.tymelyne\\..*launcher\\..*")
        })
@EnableAutoConfiguration(
        exclude = {
                DataSourceAutoConfiguration.class,
                HibernateJpaAutoConfiguration.class
        })
@EnableMongoRepositories(basePackages = "com.tymelyne.repository")
@Configuration
@EnableAsync
public class TymelyneLauncher {
    private static final String CLUSTER_TYPE = System.getenv("CLUSTER_TYPE");
    private static final String APP_ROOT = System.getenv("tymelyne");

    public static void main(String[] args) {
        SpringApplication springApplication = new SpringApplication(TymelyneLauncher.class);
        if (CLUSTER_TYPE != null && !CLUSTER_TYPE.trim().isEmpty()) {
            springApplication.setAdditionalProfiles(CLUSTER_TYPE);
        }
        System.out.println("Starting Tymelyne Launcher");
        springApplication.run(args);
    }

    @Bean
    public String getAppRoot() {
        return APP_ROOT;
    }

}