package com.agroruta.shared.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.agroruta.shared.logging.MdcKeys;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ExtendWith(MockitoExtension.class)
@DisplayName("GlobalExceptionHandler")
class GlobalExceptionHandlerTest {

    @org.mockito.Spy
    java.time.Clock reloj = new com.agroruta.shared.prueba.RelojDePrueba();

    @InjectMocks
    private GlobalExceptionHandler handler;

    @Mock
    private HttpServletRequest request;

    private static final String TRACE_ID = "test-trace-abc-123";

    @BeforeEach
    void setUp() {
        MDC.put(MdcKeys.TRACE_ID, TRACE_ID);
        when(request.getRequestURI()).thenReturn("/api/v1/farmers");
    }

    @AfterEach
    void tearDown() {
        MDC.clear();
    }

    // ── handleDuplicate ──────────────────────────────────────────────────────

    @Nested
    @DisplayName("handleDuplicate (DataIntegrityViolationException)")
    class HandleDuplicate {

        @Test
        @DisplayName("debe retornar status 409 CONFLICT")
        void shouldReturn409() {
            DataIntegrityViolationException ex = buildDataIntegrityException("Duplicate entry 'rut-123'");

            ResponseEntity<ErrorResponse> response = handler.handleDuplicate(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        }

        @Test
        @DisplayName("debe retornar errorCode AGR-002 (RESOURCE_ALREADY_EXISTS)")
        void shouldReturnCorrectErrorCode() {
            DataIntegrityViolationException ex = buildDataIntegrityException("Duplicate entry");

            ErrorResponse body = handler.handleDuplicate(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getErrorCode()).isEqualTo(ErrorCode.RESOURCE_ALREADY_EXISTS.getCode());
        }

        @Test
        @DisplayName("debe retornar el mensaje de conflicto fijo")
        void shouldReturnFixedConflictMessage() {
            DataIntegrityViolationException ex = buildDataIntegrityException("any");

            ErrorResponse body = handler.handleDuplicate(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getMessage())
                    .isEqualTo("Ya existe un registro con esos datos. Verifique e intente de nuevo.");
        }

        @Test
        @DisplayName("debe incluir el traceId del MDC en la respuesta")
        void shouldIncludeTraceId() {
            DataIntegrityViolationException ex = buildDataIntegrityException("any");

            ErrorResponse body = handler.handleDuplicate(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getTraceId()).isEqualTo(TRACE_ID);
        }

        @Test
        @DisplayName("debe incluir status 409 dentro del body")
        void shouldIncludeStatusInBody() {
            DataIntegrityViolationException ex = buildDataIntegrityException("any");

            ErrorResponse body = handler.handleDuplicate(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
        }

        private DataIntegrityViolationException buildDataIntegrityException(String causeMessage) {
            DataIntegrityViolationException ex = mock(DataIntegrityViolationException.class);
            Throwable cause = new RuntimeException(causeMessage);
            when(ex.getMostSpecificCause()).thenReturn(cause);
            return ex;
        }
    }

    // ── handleNotFound ───────────────────────────────────────────────────────

    @Nested
    @DisplayName("handleNotFound (ResourceNotFoundException)")
    class HandleNotFound {

        @Test
        @DisplayName("debe retornar status 404 NOT_FOUND")
        void shouldReturn404() {
            ResourceNotFoundException ex = new ResourceNotFoundException("Agricultor", 5L);

            ResponseEntity<ErrorResponse> response = handler.handleNotFound(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        @DisplayName("debe retornar el errorCode del enum de la excepción")
        void shouldReturnExceptionErrorCode() {
            ResourceNotFoundException ex = new ResourceNotFoundException("Predio", 99L);

            ErrorResponse body = handler.handleNotFound(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getErrorCode()).isEqualTo(ErrorCode.RESOURCE_NOT_FOUND.getCode());
        }

        @Test
        @DisplayName("debe retornar el mensaje generado por la excepción")
        void shouldReturnExceptionMessage() {
            ResourceNotFoundException ex = new ResourceNotFoundException("Cultivo", 7L);

            ErrorResponse body = handler.handleNotFound(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getMessage()).isEqualTo("Cultivo con id '7' no fue encontrado");
        }

        @Test
        @DisplayName("debe incluir el traceId del MDC")
        void shouldIncludeTraceId() {
            ResourceNotFoundException ex = new ResourceNotFoundException("Lote", 1L);

            ErrorResponse body = handler.handleNotFound(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getTraceId()).isEqualTo(TRACE_ID);
        }

        @Test
        @DisplayName("debe propagar el errorCode personalizado si la excepción lo trae")
        void shouldPropagateCustomErrorCode() {
            ResourceNotFoundException ex =
                    new ResourceNotFoundException(ErrorCode.RESOURCE_ALREADY_EXISTS, "Código duplicado detectado");

            ErrorResponse body = handler.handleNotFound(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getErrorCode()).isEqualTo(ErrorCode.RESOURCE_ALREADY_EXISTS.getCode());
        }
    }

    // ── handleBusiness ───────────────────────────────────────────────────────

    @Nested
    @DisplayName("handleBusiness (BusinessException)")
    class HandleBusiness {

        @Test
        @DisplayName("debe retornar status 422 UNPROCESSABLE_ENTITY")
        void shouldReturn422() {
            BusinessException ex = new BusinessException("Stock insuficiente para el despacho");

            ResponseEntity<ErrorResponse> response = handler.handleBusiness(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        }

        @Test
        @DisplayName("debe retornar el errorCode del enum de la excepción")
        void shouldReturnExceptionErrorCode() {
            BusinessException ex = new BusinessException(ErrorCode.INVALID_OPERATION);

            ErrorResponse body = handler.handleBusiness(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getErrorCode()).isEqualTo(ErrorCode.INVALID_OPERATION.getCode());
        }

        @Test
        @DisplayName("un dato inválido responde 400 con AGR-020 y su mensaje")
        void datoInvalidoResponde400() {
            BusinessException ex = new DatoInvalidoException("El nombre de la finca es obligatorio.");

            ResponseEntity<ErrorResponse> response = handler.handleBusiness(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getStatus()).isEqualTo(400);
            assertThat(response.getBody().getErrorCode()).isEqualTo("AGR-020");
            assertThat(response.getBody().getMessage()).isEqualTo("El nombre de la finca es obligatorio.");
        }

        @Test
        @DisplayName("una operación que no cabe en el estado actual responde 409 con AGR-011 y su mensaje")
        void estadoInvalidoResponde409() {
            BusinessException ex = new EstadoInvalidoException("Solo se pueden aprobar nóminas en estado PENDIENTE.");

            ResponseEntity<ErrorResponse> response = handler.handleBusiness(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getStatus()).isEqualTo(409);
            assertThat(response.getBody().getErrorCode()).isEqualTo("AGR-011");
            assertThat(response.getBody().getMessage())
                    .isEqualTo("Solo se pueden aprobar nóminas en estado PENDIENTE.");
        }

        @Test
        @DisplayName("los mismos códigos lanzados como BusinessException siguen respondiendo 422")
        void losCodigosSueltosSiguenEn422() {
            assertThat(handler.handleBusiness(
                                    new BusinessException(ErrorCode.INVALID_ARGUMENT, "Falta la foto."), request)
                            .getStatusCode())
                    .isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
            assertThat(handler.handleBusiness(
                                    new BusinessException(ErrorCode.INVALID_OPERATION, "La contraseña no es correcta."),
                                    request)
                            .getStatusCode())
                    .isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        }

        @Test
        @DisplayName("debe retornar el mensaje de la excepción")
        void shouldReturnExceptionMessage() {
            BusinessException ex = new BusinessException("No se puede cerrar un ciclo abierto");

            ErrorResponse body = handler.handleBusiness(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getMessage()).isEqualTo("No se puede cerrar un ciclo abierto");
        }

        @Test
        @DisplayName("debe incluir el traceId del MDC")
        void shouldIncludeTraceId() {
            BusinessException ex = new BusinessException("Regla violada");

            ErrorResponse body = handler.handleBusiness(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getTraceId()).isEqualTo(TRACE_ID);
        }

        @Test
        @DisplayName("debe retornar 422 en el body")
        void shouldInclude422InBody() {
            BusinessException ex = new BusinessException("error");

            ErrorResponse body = handler.handleBusiness(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY.value());
        }
    }

    // ── handleValidation ─────────────────────────────────────────────────────

    @Nested
    @DisplayName("handleValidation (MethodArgumentNotValidException)")
    class HandleValidation {

        @Test
        @DisplayName("debe retornar status 400 BAD_REQUEST")
        void shouldReturn400() {
            MethodArgumentNotValidException ex =
                    buildValidationException(List.of(fieldError("nombre", "No puede estar vacío")));

            ResponseEntity<ErrorResponse> response = handler.handleValidation(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        @DisplayName("debe retornar errorCode AGR-021 (VALIDATION_FAILED)")
        void shouldReturnValidationFailedCode() {
            MethodArgumentNotValidException ex =
                    buildValidationException(List.of(fieldError("rut", "Formato inválido")));

            ErrorResponse body = handler.handleValidation(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_FAILED.getCode());
        }

        @Test
        @DisplayName("debe usar el primer error de campo como mensaje")
        void shouldUseFirstFieldErrorAsMessage() {
            MethodArgumentNotValidException ex = buildValidationException(List.of(
                    fieldError("email", "El correo no tiene un formato válido"),
                    fieldError("password", "La contraseña debe tener entre 8 y 72 caracteres")));

            ErrorResponse body = handler.handleValidation(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getMessage()).isEqualTo("El correo no tiene un formato válido");
        }

        @Test
        @DisplayName("debe usar el mensaje genérico si no hay errores de campo")
        void shouldUseGenericMessageWhenNoFieldErrors() {
            MethodArgumentNotValidException ex = buildValidationException(List.of());

            ErrorResponse body = handler.handleValidation(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getMessage()).isEqualTo("Error de validación en los datos enviados.");
        }

        @Test
        @DisplayName("debe incluir los fieldErrors en el body")
        void shouldIncludeFieldErrors() {
            MethodArgumentNotValidException ex = buildValidationException(
                    List.of(fieldError("nombre", "No puede estar vacío"), fieldError("rut", "Formato inválido")));

            ErrorResponse body = handler.handleValidation(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getFieldErrors())
                    .containsEntry("nombre", "No puede estar vacío")
                    .containsEntry("rut", "Formato inválido");
        }

        @Test
        @DisplayName("ante dos errores en el mismo campo debe conservar el primero (merge strategy)")
        void shouldKeepFirstErrorWhenSameFieldHasMultiple() {
            MethodArgumentNotValidException ex = buildValidationException(List.of(
                    fieldError("email", "primer error"), fieldError("email", "segundo error que debe ignorarse")));

            ErrorResponse body = handler.handleValidation(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getFieldErrors()).containsEntry("email", "primer error");
        }

        @Test
        @DisplayName("debe incluir el traceId del MDC")
        void shouldIncludeTraceId() {
            MethodArgumentNotValidException ex = buildValidationException(List.of(fieldError("campo", "error")));

            ErrorResponse body = handler.handleValidation(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getTraceId()).isEqualTo(TRACE_ID);
        }

        @Test
        @DisplayName("debe manejar una lista vacía de errores de campo")
        void shouldHandleEmptyFieldErrors() {
            MethodArgumentNotValidException ex = buildValidationException(List.of());

            ErrorResponse body = handler.handleValidation(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getFieldErrors()).isEmpty();
        }

        private MethodArgumentNotValidException buildValidationException(List<FieldError> fieldErrors) {
            MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
            BindingResult bindingResult = mock(BindingResult.class);
            when(ex.getBindingResult()).thenReturn(bindingResult);
            when(bindingResult.getFieldErrors()).thenReturn(fieldErrors);
            return ex;
        }

        private FieldError fieldError(String field, String message) {
            FieldError fe = mock(FieldError.class);
            when(fe.getField()).thenReturn(field);
            when(fe.getDefaultMessage()).thenReturn(message);
            return fe;
        }
    }

    // ── handleNotReadable ────────────────────────────────────────────────────
    @Nested
    @DisplayName("handleNotReadable")
    class HandleNotReadable {

        @Test
        @DisplayName("debe retornar 400 sin exponer el detalle del parser")
        void shouldReturnBadRequestWithoutParserDetails() {
            HttpMessageNotReadableException ex = mock(HttpMessageNotReadableException.class);
            when(ex.getMostSpecificCause())
                    .thenReturn(new IllegalArgumentException(
                            "Cannot deserialize value of type `MetodoPago` from String \"BITCOIN\""));

            ResponseEntity<ErrorResponse> response = handler.handleNotReadable(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getErrorCode()).isEqualTo(ErrorCode.VALIDATION_FAILED.getCode());
            assertThat(response.getBody().getMessage()).doesNotContain("MetodoPago", "BITCOIN");
        }
    }

    // ── handleIllegalArgument ────────────────────────────────────────────────

    @Nested
    @DisplayName("handleIllegalArgument (IllegalArgumentException)")
    class HandleIllegalArgument {

        @Test
        @DisplayName("debe retornar status 400 BAD_REQUEST")
        void shouldReturn400() {
            IllegalArgumentException ex = new IllegalArgumentException("Tipo de cultivo desconocido: XYZW");

            ResponseEntity<ErrorResponse> response = handler.handleIllegalArgument(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        @DisplayName("debe retornar errorCode AGR-020 (INVALID_ARGUMENT)")
        void shouldReturnInvalidArgumentCode() {
            IllegalArgumentException ex = new IllegalArgumentException("argumento inválido");

            ErrorResponse body = handler.handleIllegalArgument(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getErrorCode()).isEqualTo(ErrorCode.INVALID_ARGUMENT.getCode());
        }

        @Test
        @DisplayName("debe retornar el mensaje de la excepción")
        void shouldReturnExceptionMessage() {
            IllegalArgumentException ex = new IllegalArgumentException("El id no puede ser negativo");

            ErrorResponse body = handler.handleIllegalArgument(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getMessage()).isEqualTo("El id no puede ser negativo");
        }

        @Test
        @DisplayName("debe incluir el traceId del MDC")
        void shouldIncludeTraceId() {
            IllegalArgumentException ex = new IllegalArgumentException("error");

            ErrorResponse body = handler.handleIllegalArgument(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getTraceId()).isEqualTo(TRACE_ID);
        }
    }

    // ── handleExternal ───────────────────────────────────────────────────────

    @Nested
    @DisplayName("handleExternal (ExternalApiException)")
    class HandleExternal {

        @Test
        @DisplayName("debe retornar status 502 BAD_GATEWAY")
        void shouldReturn502() {
            ExternalApiException ex = new ExternalApiException("Timeout conectando con SIIGA");

            ResponseEntity<ErrorResponse> response = handler.handleExternal(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        }

        @Test
        @DisplayName("debe retornar errorCode AGR-501 (EXTERNAL_SERVICE_ERROR)")
        void shouldReturnExternalServiceErrorCode() {
            ExternalApiException ex = new ExternalApiException("Error externo");

            ErrorResponse body = handler.handleExternal(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getErrorCode()).isEqualTo(ErrorCode.EXTERNAL_SERVICE_ERROR.getCode());
        }

        @Test
        @DisplayName("debe retornar el mensaje de la excepción")
        void shouldReturnExceptionMessage() {
            ExternalApiException ex = new ExternalApiException("API de pagos no disponible");

            ErrorResponse body = handler.handleExternal(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getMessage()).isEqualTo("API de pagos no disponible");
        }

        @Test
        @DisplayName("debe incluir el traceId del MDC")
        void shouldIncludeTraceId() {
            ExternalApiException ex = new ExternalApiException("error externo");

            ErrorResponse body = handler.handleExternal(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getTraceId()).isEqualTo(TRACE_ID);
        }

        @Test
        @DisplayName("debe funcionar cuando la excepción trae causa encadenada")
        void shouldWorkWithCause() {
            Throwable cause = new RuntimeException("Connection refused");
            ExternalApiException ex = new ExternalApiException("Error en AGROSAVIA", cause);

            ResponseEntity<ErrorResponse> response = handler.handleExternal(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        }
    }

    // ── handleGeneral ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("handleGeneral (Exception catch-all)")
    class HandleGeneral {

        @Test
        @DisplayName("debe retornar status 500 INTERNAL_SERVER_ERROR")
        void shouldReturn500() {
            Exception ex = new RuntimeException("fallo inesperado en el scheduler");

            ResponseEntity<ErrorResponse> response = handler.handleGeneral(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        @Test
        @DisplayName("debe retornar errorCode AGR-500 (INTERNAL_ERROR)")
        void shouldReturnInternalErrorCode() {
            Exception ex = new RuntimeException("error genérico");

            ErrorResponse body = handler.handleGeneral(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getErrorCode()).isEqualTo(ErrorCode.INTERNAL_ERROR.getCode());
        }

        @Test
        @DisplayName("el mensaje del body debe incluir el traceId como referencia para soporte")
        void shouldIncludeTraceIdInMessage() {
            Exception ex = new RuntimeException("error");

            ErrorResponse body = handler.handleGeneral(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getMessage()).contains(TRACE_ID);
        }

        @Test
        @DisplayName("el traceId en el campo traceId del body debe coincidir con el del MDC")
        void shouldIncludeTraceIdInField() {
            Exception ex = new RuntimeException("error");

            ErrorResponse body = handler.handleGeneral(ex, request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getTraceId()).isEqualTo(TRACE_ID);
        }

        @Test
        @DisplayName("debe capturar cualquier subtipo de Exception")
        void shouldCatchAnyExceptionSubtype() {
            when(request.getMethod()).thenReturn("POST");

            Exception ex = new NullPointerException("null en servicio de liquidación");

            ResponseEntity<ErrorResponse> response = handler.handleGeneral(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        @Test
        @DisplayName("el body debe tener status 500")
        void shouldInclude500InBody() {
            when(request.getMethod()).thenReturn("GET");

            ErrorResponse body =
                    handler.handleGeneral(new RuntimeException("err"), request).getBody();

            assertThat(body).isNotNull();
            assertThat(body.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    // ── Códigos HTTP correctos por tipo de error ────────────────────────────
    @Nested
    @DisplayName("Mapeo de códigos HTTP")
    class StatusMapping {

        @Test
        @DisplayName("BusinessException de duplicado debe retornar 409 CONFLICT")
        void duplicateBusinessExceptionShouldReturn409() {
            BusinessException ex =
                    new BusinessException(ErrorCode.RESOURCE_ALREADY_EXISTS, "Ya existe un trabajador con cédula: 123");

            ResponseEntity<ErrorResponse> response = handler.handleBusiness(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
            assertThat(response.getBody().getMessage()).contains("123");
        }

        @Test
        @DisplayName("Un fallo interno de AgroRuta debe retornar 500 sin exponer el detalle")
        void falloInternoShouldReturn500() {
            FalloInternoException ex = new FalloInternoException("No se pudo descifrar: clave AES vencida");

            ResponseEntity<ErrorResponse> response = handler.handleIllegalState(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
            assertThat(response.getBody().getMessage()).doesNotContain("AES");
        }

        @Test
        @DisplayName("IllegalStateException de una librería debe retornar 500 sin exponer el mensaje")
        void libraryIllegalStateShouldReturn500() {
            IllegalStateException ex = new IllegalStateException("detalle interno de hibernate");
            ex.setStackTrace(
                    new StackTraceElement[] {new StackTraceElement("org.hibernate.Session", "flush", "Session.java", 10)
                    });

            ResponseEntity<ErrorResponse> response = handler.handleIllegalState(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
            assertThat(response.getBody().getMessage()).doesNotContain("hibernate");
        }

        @Test
        @DisplayName("Parámetro con tipo inválido debe retornar 400")
        void typeMismatchShouldReturn400() {
            MethodArgumentTypeMismatchException ex = mock(MethodArgumentTypeMismatchException.class);
            when(ex.getName()).thenReturn("id");

            ResponseEntity<ErrorResponse> response = handler.handleTypeMismatch(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody().getMessage()).contains("'id'");
        }

        @Test
        @DisplayName("Parámetro obligatorio ausente debe retornar 400")
        void missingParamShouldReturn400() {
            MissingServletRequestParameterException ex =
                    new MissingServletRequestParameterException("inicio", "LocalDate");

            ResponseEntity<ErrorResponse> response = handler.handleMissingParam(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody().getMessage()).contains("inicio");
        }

        @Test
        @DisplayName("Ruta inexistente debe retornar 404")
        void noResourceShouldReturn404() {
            NoResourceFoundException ex = mock(NoResourceFoundException.class);

            ResponseEntity<ErrorResponse> response = handler.handleNoResource(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
            assertThat(response.getBody().getErrorCode()).isEqualTo(ErrorCode.RESOURCE_NOT_FOUND.getCode());
        }

        @Test
        @DisplayName("Método HTTP no soportado debe retornar 405")
        void methodNotSupportedShouldReturn405() {
            HttpRequestMethodNotSupportedException ex = new HttpRequestMethodNotSupportedException("PUT");

            ResponseEntity<ErrorResponse> response = handler.handleMethodNotSupported(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
            assertThat(response.getBody().getMessage()).contains("PUT");
        }

        @Test
        @DisplayName("Cuenta desactivada debe retornar 401 con mensaje claro")
        void disabledShouldReturn401() {
            ResponseEntity<ErrorResponse> response = handler.handleDisabled(
                    new org.springframework.security.authentication.DisabledException("disabled"), request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
            assertThat(response.getBody().getMessage()).contains("desactivada");
        }

        @Test
        @DisplayName("Content-Type no soportado debe retornar 415")
        void mediaTypeShouldReturn415() {
            HttpMediaTypeNotSupportedException ex = new HttpMediaTypeNotSupportedException("text/plain");

            ResponseEntity<ErrorResponse> response = handler.handleMediaType(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
        }
    }

    // ── Comportamiento del MDC ───────────────────────────────────────────────

    @Nested
    @DisplayName("Comportamiento cuando el MDC no tiene traceId")
    class MdcAbsent {

        @BeforeEach
        void clearMdc() {
            MDC.clear(); // sobreescribe el setUp del padre
            when(request.getRequestURI()).thenReturn("/api/v1/test");
        }

        @Test
        @DisplayName("handleNotFound debe funcionar sin lanzar excepción cuando el MDC está vacío")
        void handleNotFoundShouldNotFailWithoutMdc() {
            ResourceNotFoundException ex = new ResourceNotFoundException("Entidad", 1L);

            ResponseEntity<ErrorResponse> response = handler.handleNotFound(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getTraceId()).isNull();
        }

        @Test
        @DisplayName("handleGeneral debe funcionar sin lanzar excepción cuando el MDC está vacío")
        void handleGeneralShouldNotFailWithoutMdc() {
            when(request.getMethod()).thenReturn("DELETE");
            Exception ex = new RuntimeException("error sin traceId");

            ResponseEntity<ErrorResponse> response = handler.handleGeneral(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
