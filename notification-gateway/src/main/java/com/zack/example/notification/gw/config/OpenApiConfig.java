package com.zack.example.notification.gw.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.tags.Tag;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Notification API")
                .version("1.0.0")
                .description("REST API for sending notifications via Kafka messaging")
                .contact(new Contact()
                    .name("API Support")
                    .email("support@example.com")))
            .addTagsItem(new Tag()
                .name("Notifications")
                .description("API endpoints for managing notification events"));
    }
}