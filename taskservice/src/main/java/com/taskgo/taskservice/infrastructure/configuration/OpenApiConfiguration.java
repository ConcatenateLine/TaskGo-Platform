package com.taskgo.taskservice.infrastructure.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI taskGoOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("TaskGo API")
                        .description("Task Management Service API")
                        .version("v1.0.0"));
    }
}
