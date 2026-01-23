package com.taskgo.userservice.infrastructure.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI taskGoOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("TaskGo User Service API")
                        .description("User Management Service API")
                        .version("v1.0.0"));
    }
}