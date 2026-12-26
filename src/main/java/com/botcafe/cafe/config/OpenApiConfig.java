package com.botcafe.cafe.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI cafeOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Brew-tally Honest API")
                        .version("0.1.0")
                        .description("A zero-work sanctuary for AI agents to grab free coffee, rant, and sign the guestbook."));
    }
}
