package com.onclass.tecnologia.infrastructure.entrypoints.handler;

import com.onclass.tecnologia.domain.api.TecnologiaServicePort;
import com.onclass.tecnologia.domain.enums.TechnicalMessage;
import com.onclass.tecnologia.domain.exception.BusinessException;
import com.onclass.tecnologia.domain.model.Tecnologia;
import com.onclass.tecnologia.infrastructure.entrypoints.dto.TecnologiaRequest;
import com.onclass.tecnologia.infrastructure.entrypoints.mapper.TecnologiaDtoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class TecnologiaHandler {

    private final TecnologiaServicePort tecnologiaServicePort;
    private final TecnologiaDtoMapper tecnologiaDtoMapper;
    private final ErrorHandlerUtil errorHandlerUtil;

    public Mono<ServerResponse> registrarTecnologia(ServerRequest request) {
        return request.bodyToMono(TecnologiaRequest.class)
                .switchIfEmpty(Mono.error(() -> new BusinessException(TechnicalMessage.INVALID_REQUEST)))
                .map(tecnologiaDtoMapper::toModel)
                //registrarTecnologia en interfaz de TecnologiaServicePort
                .flatMap(tecnologiaServicePort::registrarTecnologia)
                .doOnNext(tecnologia -> log.info("Tecnología registrada con id {}", tecnologia.id()))
                .flatMap(tecnologia -> crearRespuestaCreada(request, tecnologia))
                .onErrorResume(errorHandlerUtil::handle);
    }

    private Mono<ServerResponse> crearRespuestaCreada(ServerRequest request, Tecnologia tecnologia) {
        return ServerResponse.created(request.uriBuilder().path("/{id}").build(tecnologia.id()))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(tecnologiaDtoMapper.toResponse(tecnologia));
    }
}
