package com.onclass.tecnologia.domain.api;

import com.onclass.tecnologia.domain.model.Tecnologia;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface TecnologiaServicePort {

    Mono<Tecnologia> registrarTecnologia(Tecnologia tecnologia);

    /**
     * Retorna las tecnologías encontradas; los ids que no existen se omiten.
     */
    Flux<Tecnologia> consultarTecnologiasPorIds(List<Long> ids);

    /**
     * Elimina las tecnologías con los ids dados. Es idempotente: los ids que no existen se ignoran.
     */
    Mono<Void> eliminarTecnologiasPorIds(List<Long> ids);
}
