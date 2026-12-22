package com.onclass.tecnologia.infrastructure.entrypoints.handler;

import com.onclass.tecnologia.domain.enums.TechnicalMessage;
import com.onclass.tecnologia.domain.exception.BusinessException;
import com.onclass.tecnologia.domain.exception.TechnicalException;
import com.onclass.tecnologia.infrastructure.entrypoints.dto.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.EntityResponse;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import org.springframework.web.server.UnsupportedMediaTypeStatusException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class ErrorHandlerUtilTest {

    private final ErrorHandlerUtil errorHandlerUtil = new ErrorHandlerUtil();

    @Test
    void businessExceptionUsaStatusYCodeDeSuTechnicalMessage(CapturedOutput output) {
        verificarRespuesta(new BusinessException(TechnicalMessage.TECNOLOGIA_ALREADY_EXISTS),
                409, "TEC-409", "La tecnología ya existe");
        assertThat(output).doesNotContain("Error no controlado");
    }

    @Test
    void technicalExceptionUsaStatusYCodeDeSuTechnicalMessage(CapturedOutput output) {
        // Un valor distinto de INTERNAL_ERROR distingue este caso del genérico
        verificarRespuesta(new TechnicalException(TechnicalMessage.TECNOLOGIA_NOT_FOUND),
                404, "TEC-404", "Tecnología no encontrada");
        assertThat(output).doesNotContain("Error no controlado");
    }

    @Test
    void cuerpoIlegibleResponde400ConSolicitudInvalida(CapturedOutput output) {
        verificarRespuesta(new ServerWebInputException("JSON malformado"),
                400, "TEC-400", "La solicitud no es válida");
        assertThat(output).doesNotContain("Error no controlado");
    }

    @Test
    void mediaTypeNoSoportadoResponde400ConSolicitudInvalida(CapturedOutput output) {
        verificarRespuesta(new UnsupportedMediaTypeStatusException("text/plain"),
                400, "TEC-400", "La solicitud no es válida");
        assertThat(output).doesNotContain("Error no controlado");
    }

    @Test
    void otraExcepcionResponde500SinFiltrarElDetalleYLogueaElStacktrace(CapturedOutput output) {
        verificarRespuesta(new IllegalStateException("detalle interno"),
                500, "TEC-500", "Error interno del servicio");
        assertThat(output)
                .contains("Error no controlado")
                .contains("java.lang.IllegalStateException: detalle interno")
                .contains("at " + ErrorHandlerUtilTest.class.getName());
    }

    private void verificarRespuesta(Throwable error, int status, String code, String message) {
        Instant antes = Instant.now();
        Mono<ServerResponse> respuesta = Mono.<ServerResponse>error(error)
                .onErrorResume(errorHandlerUtil::handle);

        StepVerifier.create(respuesta)
                .assertNext(response -> {
                    assertThat(response.statusCode().value()).isEqualTo(status);
                    assertThat(response.headers().getContentType()).isEqualTo(MediaType.APPLICATION_JSON);
                    assertThat(response).isInstanceOf(EntityResponse.class);
                    ErrorResponse body = (ErrorResponse) ((EntityResponse<?>) response).entity();
                    assertThat(body.code()).isEqualTo(code);
                    assertThat(body.message()).isEqualTo(message);
                    assertThat(body.timestamp()).isBetween(antes, Instant.now());
                })
                .verifyComplete();
    }
}
