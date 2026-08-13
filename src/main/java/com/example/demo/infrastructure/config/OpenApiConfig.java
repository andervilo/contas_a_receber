package com.example.demo.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI demoOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Contas a Receber")
                        .description("API para gestão de clientes, títulos, recebimentos e posição de contas a receber.")
                        .version("v1")
                        .contact(new Contact().name("Equipe de Contas a Receber")));
    }
}
