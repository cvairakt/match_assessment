package com.accepted.assessment.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger documentation configuration.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Describes the API metadata shown in the Swagger UI.
     *
     * @return the configured {@link OpenAPI} instance
     */
    @Bean
    public OpenAPI matchManagementOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Match Management API")
                .description("RESTful API for managing sports matches and their betting odds")
                .version("1.0.0"));
    }
}