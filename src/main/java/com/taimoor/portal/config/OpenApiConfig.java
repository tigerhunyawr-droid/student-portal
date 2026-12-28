package com.taimoor.portal.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("Student Portal API")
                .version("1.0.0")
                .description("Students, courses, enrolments, attendance, grades and CGPA, "
                        + "timetable, notices and admin statistics for a university student portal."));
    }
}
