package com.epam.booking_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bookingSysOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Booking system API")
                        .description("API for booking service")
                        .version("1.0.0"));
    }
}
