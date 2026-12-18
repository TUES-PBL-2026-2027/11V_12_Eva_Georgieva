package com.phagematch.api.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "PhageMatch API",
        version = "v1",
        description = "Bacteriophage therapy coordination platform"
    )
)
public class OpenApiConfig {
}
