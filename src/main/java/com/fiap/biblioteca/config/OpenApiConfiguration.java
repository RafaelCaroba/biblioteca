package com.fiap.biblioteca.config;

import com.fiap.biblioteca.api.ApiExceptionHandler.ApiError;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "API Biblioteca",
        version = "1.0",
        description = """
                API para gerenciamento de livros, exemplares, usuários, empréstimos e reservas.
                As listagens paginadas usam page (iniciando em 0) e size (padrão 20, máximo 100).
                A ordenação pode ser informada com sort=campo,asc ou sort=campo,desc;
                para múltiplos campos, repita o parâmetro sort.
                O retorno contém content e page (size, number, totalElements e totalPages).
                As datas de negócio seguem o fuso America/Sao_Paulo.
                As respostas de erro possuem timestamp, status, code, message e details (quando aplicável).
                Erros 400 incluem VALIDACAO_FALHOU, PARAMETRO_INVALIDO, JSON_INVALIDO e JSON_MALFORMADO.
                Uma violação de integridade pode retornar 409 (VIOLACAO_INTEGRIDADE);
                erros inesperados retornam 500 (ERRO_INTERNO).
                """
))
public class OpenApiConfiguration {

    @Bean
    OpenAPI bibliotecaOpenApi() {
        Components components = new Components();
        ModelConverters.getInstance().read(ApiError.class).forEach(components::addSchemas);
        components.addResponses("RequisicaoInvalida", erro(
                "Dados, JSON ou parâmetro inválido. Exemplo: validação de usuário.",
                Map.of("timestamp", "2026-01-01T12:00:00Z", "status", 400,
                        "code", "VALIDACAO_FALHOU", "message", "Um ou mais campos da requisição são inválidos.",
                        "details", Map.of("nome", "O campo nome não pode estar nulo ou vazio."))));
        components.addResponses("NaoEncontrado", erro(
                "Recurso informado não encontrado. Exemplo: livro inexistente.",
                Map.of("timestamp", "2026-01-01T12:00:00Z", "status", 404,
                        "code", "LIVRO_NAO_ENCONTRADO",
                        "message", "Livro não encontrado para o id: 123e4567-e89b-12d3-a456-426614174000")));
        components.addResponses("Conflito", erro(
                "Operação em conflito com uma regra de negócio ou de integridade. Exemplo: ISBN duplicado.",
                Map.of("timestamp", "2026-01-01T12:00:00Z", "status", 409,
                        "code", "ISBN_DUPLICADO", "message", "O ISBN informado já está cadastrado: 9780321125217")));
        return new OpenAPI().components(components);
    }

    private ApiResponse erro(String descricao, Map<String, Object> exemplo) {
        Map<String, Object> corpo = new LinkedHashMap<>(exemplo);
        corpo.putIfAbsent("details", null);
        MediaType json = new MediaType()
                .schema(new Schema<>().$ref("#/components/schemas/ApiError"))
                .addExamples("exemplo", new Example().value(corpo));
        return new ApiResponse().description(descricao)
                .content(new Content().addMediaType("application/json", json));
    }
}
