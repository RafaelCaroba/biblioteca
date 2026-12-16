package com.fiap.biblioteca.api;

import com.fiap.biblioteca.livro.exception.IsbnDuplicadoException;
import com.fiap.biblioteca.livro.exception.LivroNaoEncontradoException;
import com.fiap.biblioteca.reserva.exception.ReservaDuplicadaAtivaException;
import com.fiap.biblioteca.reserva.exception.ReservaNaoCancelavelException;
import com.fiap.biblioteca.reserva.exception.ReservaNaoEncontradaException;
import com.fiap.biblioteca.reserva.exception.ReservaNaoPermitidaException;
import com.fiap.biblioteca.usuario.exception.EmailDuplicadoException;
import com.fiap.biblioteca.usuario.exception.UsuarioNaoEncontradoException;
import com.fiap.biblioteca.emprestimo.exception.EmprestimoNaoAtivoException;
import com.fiap.biblioteca.emprestimo.exception.EmprestimoNaoEncontradoException;
import com.fiap.biblioteca.emprestimo.exception.ExemplarIndisponivelException;
import com.fiap.biblioteca.emprestimo.exception.ExemplarNaoEncontradoException;
import com.fiap.biblioteca.emprestimo.exception.UsuarioComEmprestimoAtivoException;
import com.fiap.biblioteca.exemplar.exception.CodigoTomboDuplicadoException;
import com.fiap.biblioteca.exemplar.exception.ExemplarOperacaoNaoPermitidaException;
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
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<ApiError> handleRecursoNaoEncontrado(Exception ex) {
        return buildResponse(HttpStatus.NOT_FOUND, "RECURSO_NAO_ENCONTRADO",
                "O recurso solicitado não foi encontrado.", null);
    }

    @ExceptionHandler(LivroNaoEncontradoException.class)
    public ResponseEntity<ApiError> handleLivroNaoEncontrado(LivroNaoEncontradoException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, "LIVRO_NAO_ENCONTRADO", ex.getMessage(), null);
    }

    @ExceptionHandler(IsbnDuplicadoException.class)
    public ResponseEntity<ApiError> handleIsbnDuplicado(IsbnDuplicadoException ex) {
        return buildResponse(HttpStatus.CONFLICT, "ISBN_DUPLICADO", ex.getMessage(), null);
    }

    @ExceptionHandler(UsuarioNaoEncontradoException.class)
    public ResponseEntity<ApiError> handleUsuarioNaoEncontrado(UsuarioNaoEncontradoException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, "USUARIO_NAO_ENCONTRADO", ex.getMessage(), null);
    }

    @ExceptionHandler(EmailDuplicadoException.class)
    public ResponseEntity<ApiError> handleEmailDuplicado(EmailDuplicadoException ex) {
        return buildResponse(HttpStatus.CONFLICT, "EMAIL_DUPLICADO", ex.getMessage(), null);
    }

    @ExceptionHandler(UsuarioComEmprestimoAtivoException.class)
    public ResponseEntity<ApiError> handleUsuarioComEmprestimoAtivo(UsuarioComEmprestimoAtivoException ex) {
        return buildResponse(HttpStatus.CONFLICT, "USUARIO_COM_EMPRESTIMO_ATIVO", ex.getMessage(), null);
    }

    @ExceptionHandler(ExemplarIndisponivelException.class)
    public ResponseEntity<ApiError> handleExemplarIndisponivel(ExemplarIndisponivelException ex) {
        return buildResponse(HttpStatus.CONFLICT, "EXEMPLAR_INDISPONIVEL", ex.getMessage(), null);
    }

    @ExceptionHandler(EmprestimoNaoAtivoException.class)
    public ResponseEntity<ApiError> handleEmprestimoNaoAtivo(EmprestimoNaoAtivoException ex) {
        return buildResponse(HttpStatus.CONFLICT, "EMPRESTIMO_NAO_ATIVO", ex.getMessage(), null);
    }

    @ExceptionHandler(EmprestimoNaoEncontradoException.class)
    public ResponseEntity<ApiError> handleEmprestimoNaoEncontrado(EmprestimoNaoEncontradoException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, "EMPRESTIMO_NAO_ENCONTRADO", ex.getMessage(), null);
    }

    @ExceptionHandler(ExemplarNaoEncontradoException.class)
    public ResponseEntity<ApiError> handleExemplarNaoEncontrado(ExemplarNaoEncontradoException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, "EXEMPLAR_NAO_ENCONTRADO", ex.getMessage(), null);
    }

    @ExceptionHandler(CodigoTomboDuplicadoException.class)
    public ResponseEntity<ApiError> handleCodigoTomboDuplicado(CodigoTomboDuplicadoException ex) {
        return buildResponse(HttpStatus.CONFLICT, "CODIGO_TOMBO_DUPLICADO", ex.getMessage(), null);
    }

    @ExceptionHandler(ExemplarOperacaoNaoPermitidaException.class)
    public ResponseEntity<ApiError> handleExemplarOperacaoNaoPermitida(ExemplarOperacaoNaoPermitidaException ex) {
        return buildResponse(HttpStatus.CONFLICT, "EXEMPLAR_OPERACAO_NAO_PERMITIDA", ex.getMessage(), null);
    }

    @ExceptionHandler(ReservaNaoEncontradaException.class)
    public ResponseEntity<ApiError> handleReservaNaoEncontrada(ReservaNaoEncontradaException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, "RESERVA_NAO_ENCONTRADA", ex.getMessage(), null);
    }

    @ExceptionHandler(ReservaDuplicadaAtivaException.class)
    public ResponseEntity<ApiError> handleReservaDuplicadaAtiva(ReservaDuplicadaAtivaException ex) {
        return buildResponse(HttpStatus.CONFLICT, "RESERVA_DUPLICADA_ATIVA", ex.getMessage(), null);
    }

    @ExceptionHandler(ReservaNaoPermitidaException.class)
    public ResponseEntity<ApiError> handleReservaNaoPermitida(ReservaNaoPermitidaException ex) {
        return buildResponse(HttpStatus.CONFLICT, "RESERVA_NAO_PERMITIDA", ex.getMessage(), null);
    }

    @ExceptionHandler(ReservaNaoCancelavelException.class)
    public ResponseEntity<ApiError> handleReservaNaoCancelavel(ReservaNaoCancelavelException ex) {
        return buildResponse(HttpStatus.CONFLICT, "RESERVA_NAO_CANCELAVEL", ex.getMessage(), null);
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
                "VALIDACAO_FALHOU",
                "Um ou mais campos da requisição são inválidos.",
                details
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = "Formato inválido para o parâmetro '" + ex.getName() + "'.";
        Map<String, String> details = new LinkedHashMap<>();
        details.put("parametro", ex.getName());
        if (ex.getRequiredType() != null) {
            details.put("tipoEsperado", ex.getRequiredType().getSimpleName());
        }

        return buildResponse(HttpStatus.BAD_REQUEST, "PARAMETRO_INVALIDO", message, details);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleMessageNotReadable(HttpMessageNotReadableException ex) {
        Throwable invalidFormat = findCauseByTypeName(ex, "InvalidFormatException");
        if (invalidFormat != null) {
            String campo = extractFieldPath(invalidFormat);

            String message = campo.isBlank()
                    ? "Formato inválido em um campo do corpo da requisição."
                    : "Formato inválido para o campo '" + campo + "'.";

            return buildResponse(BAD_REQUEST, "JSON_INVALIDO",
                    message, null);
        }

        Throwable jsonParse = findCauseByTypeName(ex, "JsonParseException");
        if (jsonParse != null) {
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

    private Throwable findCauseByTypeName(Throwable ex, String targetTypeSimpleName) {
        Throwable current = ex;
        while (current != null) {
            if (isTypeInHierarchy(current.getClass(), targetTypeSimpleName)) {
                return current;
            }
            current = current.getCause();
        }
        return null;
    }

    private boolean isTypeInHierarchy(Class<?> type, String targetTypeSimpleName) {
        Class<?> current = type;
        while (current != null) {
            if (current.getSimpleName().equals(targetTypeSimpleName)) {
                return true;
            }
            current = current.getSuperclass();
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private String extractFieldPath(Throwable exception) {
        try {
            Object path = exception.getClass().getMethod("getPath").invoke(exception);
            if (!(path instanceof Iterable<?> iterablePath)) {
                return "";
            }

            List<String> fields = new ArrayList<>();
            for (Object reference : iterablePath) {
                if (reference == null) {
                    continue;
                }
                Object fieldName = reference.getClass().getMethod("getFieldName").invoke(reference);
                if (fieldName instanceof String field && !field.isBlank()) {
                    fields.add(field);
                }
            }
            return String.join(".", fields);
        } catch (ReflectiveOperationException ex) {
            return "";
        }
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
