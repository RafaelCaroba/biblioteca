package com.fiap.biblioteca.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "API Biblioteca",
        version = "1.0",
        description = "API para gerenciamento de livros, exemplares, usuários, empréstimos e reservas."
))
public class OpenApiConfiguration {
}
