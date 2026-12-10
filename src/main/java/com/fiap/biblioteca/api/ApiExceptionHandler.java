package com.fiap.biblioteca.api;

import com.fiap.biblioteca.livro.exception.IsbnDuplicadoException;
import com.fiap.biblioteca.livro.exception.LivroNaoEncontradoException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(LivroNaoEncontradoException.class)
    public ResponseEntity<ApiError> handleLivroNaoEncontrado(LivroNaoEncontradoException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, "LIVRO_NAO_ENCONTRADO", ex.getMessage(), null);
    }

    @ExceptionHandler(IsbnDuplicadoException.class)
    public ResponseEntity<ApiError> handleIsbnDuplicado(IsbnDuplicadoException ex) {
        return buildResponse(HttpStatus.CONFLICT, "ISBN_DUPLICADO", ex.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleBeanValidation(MethodArgumentNotValidException ex) {
        Map<String, String> details = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fieldError -> fieldError.getDefaultMessage() == null ? "Valor inválido." : fieldError.getDefaultMessage(),
                        (first, ignored) -> first,
                        LinkedHashMap::new
                ));

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "FALHA_VALIDACAO",
                "Um ou mais campos da requisição são inválidos.",
                details
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = "Formato inválido para o parâmetro '" + ex.getName() + "'.";
        return buildResponse(HttpStatus.BAD_REQUEST, "PARAMETRO_INVALIDO", message, null);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleMessageNotReadable(HttpMessageNotReadableException ex) {

        Throwable root = ex.getMostSpecificCause();

        if (root instanceof InvalidFormatException ife) {
            String campo = ife.getPath().stream()
                    .map(ref -> ref.getFieldName())
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining("."));

            return buildResponse(BAD_REQUEST, "JSON_INVALIDO",
                    "Formato inválido para o campo '" + campo + "'.", null);
        }

        if (root instanceof JsonParseException) {
            return buildResponse(
                    BAD_REQUEST,
                    "JSON_MALFORMADO",
                    "JSON malformado. Verifique a sintaxe do corpo da requisição.",
                    null
            );
        }

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "JSON_INVALIDO",
                "Corpo da requisição inválido ou malformado.",
                null
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        log.warn("Violação de integridade no banco de dados.", ex);
        return buildResponse(
                HttpStatus.CONFLICT,
                "VIOLACAO_INTEGRIDADE",
                "A operação violou uma regra de integridade de dados.",
                null
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception ex) {
        log.error("Erro inesperado na API.", ex);
        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "ERRO_INTERNO",
                "Erro interno inesperado.",
                null
        );
    }

    private ResponseEntity<ApiError> buildResponse(
            HttpStatus status,
            String code,
            String message,
            Map<String, String> details
    ) {
        ApiError apiError = new ApiError(
                Instant.now(),
                status.value(),
                code,
                message,
                details
        );

        return ResponseEntity.status(status).body(apiError);
    }

    public record ApiError(
            Instant timestamp,
            int status,
            String code,
            String message,
            Map<String, String> details
    ) {
    }
}
