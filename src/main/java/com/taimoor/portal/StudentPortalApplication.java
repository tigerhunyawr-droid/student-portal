package com.taimoor.portal;

import com.taimoor.portal.config.PortalProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(PortalProperties.class)
public class StudentPortalApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudentPortalApplication.class, args);
    }
}
