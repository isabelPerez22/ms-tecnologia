package com.onclass.tecnologia.domain.usecase;

import com.onclass.tecnologia.domain.api.TecnologiaServicePort;
import com.onclass.tecnologia.domain.enums.TechnicalMessage;
import com.onclass.tecnologia.domain.exception.BusinessException;
import com.onclass.tecnologia.domain.model.Tecnologia;
import com.onclass.tecnologia.domain.spi.TecnologiaPersistencePort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class TecnologiaUseCase implements TecnologiaServicePort {

    private final TecnologiaPersistencePort tecnologiaPersistencePort;

    @Override
    public Mono<Tecnologia> registrarTecnologia(Tecnologia tecnologia) {
        return Mono.justOrEmpty(tecnologia)
                .switchIfEmpty(Mono.error(() -> new BusinessException(TechnicalMessage.INVALID_REQUEST)))
                .map(TecnologiaUseCase::normalizar)
                .flatMap(TecnologiaUseCase::validar)
                // verificarNombreDisponible en TecnologiaPersistenceAdapter infra adapter
                .flatMap(this::verificarNombreDisponible)
                .flatMap(tecnologiaPersistencePort::save);
    }

    private static Tecnologia normalizar(Tecnologia tecnologia) {
        return tecnologia.toBuilder()
                .nombre(recortar(tecnologia.nombre()))
                .descripcion(recortar(tecnologia.descripcion()))
                .build();
    }

    private static String recortar(String valor) {
        return valor == null ? null : valor.trim();
    }

    private static Mono<Tecnologia> validar(Tecnologia tecnologia) {
        if (esTextoInvalido(tecnologia.nombre(), Tecnologia.LONGITUD_MAXIMA_NOMBRE)) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_NOMBRE));
        }
        if (esTextoInvalido(tecnologia.descripcion(), Tecnologia.LONGITUD_MAXIMA_DESCRIPCION)) {
            return Mono.error(new BusinessException(TechnicalMessage.INVALID_DESCRIPCION));
        }
        return Mono.just(tecnologia);
    }

    private static boolean esTextoInvalido(String valor, int longitudMaxima) {
        return valor == null || valor.isEmpty() || valor.length() > longitudMaxima;
    }

    private Mono<Tecnologia> verificarNombreDisponible(Tecnologia tecnologia) {
        return tecnologiaPersistencePort.existsByNombre(tecnologia.nombre())
                .filter(existe -> !existe)
                .map(disponible -> tecnologia)
                .switchIfEmpty(Mono.error(() -> new BusinessException(TechnicalMessage.TECNOLOGIA_ALREADY_EXISTS)));
    }
}
