package com.temlob.configuration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.scheduling.annotation.EnableAsync;

@ComponentScan(
        basePackages = {"com.temlob"},
        excludeFilters = {
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com\\.temlob\\..*launcher\\..*")
        })
@EnableAutoConfiguration(
        exclude = {
                MongoAutoConfiguration.class,
                MongoDataAutoConfiguration.class,
                DataSourceAutoConfiguration.class,
                HibernateJpaAutoConfiguration.class
        })
@Configuration
@EnableAsync
public class TemlobLauncher {
    private static final String CLUSTER_TYPE = System.getenv("CLUSTER_TYPE");
    private static final String APP_ROOT = System.getenv("temlob");

    public static void main(String[] args) {
        SpringApplication springApplication = new SpringApplication(TemlobLauncher.class);
        if (CLUSTER_TYPE != null && !CLUSTER_TYPE.trim().isEmpty()) {
            springApplication.setAdditionalProfiles(CLUSTER_TYPE);
        }
        System.out.println("Starting Temlob Launcher");
        springApplication.run(args);
    }

    @Bean
    public String getAppRoot() {
        return APP_ROOT;
    }

}