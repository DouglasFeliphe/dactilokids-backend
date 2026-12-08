package com.dactilokids.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {
    @Bean
  public OpenAPI dactilokidsOpenApi() {
    return new OpenAPI()
        .info(
            new Info()
                .title("DactiloKids API")
                .description("API REST do painel administrativo DactiloKids")
                .version("v1")
        );
  }
    
}
