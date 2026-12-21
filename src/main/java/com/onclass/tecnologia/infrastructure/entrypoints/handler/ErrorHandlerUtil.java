package com.onclass.tecnologia.infrastructure.entrypoints.handler;

import com.onclass.tecnologia.domain.enums.TechnicalMessage;
import com.onclass.tecnologia.domain.exception.BusinessException;
import com.onclass.tecnologia.domain.exception.TechnicalException;
import com.onclass.tecnologia.infrastructure.entrypoints.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.time.Instant;

/**
 * Traduce errores a respuestas HTTP. Uso al final de la cadena de cada handler:
 * <pre>{@code
 * return servicePort.operacion(...)
 *         .flatMap(resultado -> ServerResponse.ok().bodyValue(resultado))
 *         .onErrorResume(errorHandlerUtil::handle);
 * }</pre>
 */
@Slf4j
@Component
public class ErrorHandlerUtil {

    public Mono<ServerResponse> handle(Throwable error) {
        if (error instanceof BusinessException businessException) {
            return buildResponse(businessException.getTechnicalMessage());
        }
        if (error instanceof TechnicalException technicalException) {
            return buildResponse(technicalException.getTechnicalMessage());
        }
        log.error("Error no controlado", error);
        return buildResponse(TechnicalMessage.INTERNAL_ERROR);
    }

    private Mono<ServerResponse> buildResponse(TechnicalMessage technicalMessage) {
        return ServerResponse.status(technicalMessage.getHttpStatus())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new ErrorResponse(
                        technicalMessage.getCode(),
                        technicalMessage.getMessage(),
                        Instant.now()));
    }
}
