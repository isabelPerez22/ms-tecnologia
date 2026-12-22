package com.onclass.tecnologia.domain.spi;

import com.onclass.tecnologia.domain.model.Tecnologia;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface TecnologiaPersistencePort {

    Mono<Tecnologia> save(Tecnologia tecnologia);

    /**
     * Indica si ya existe una tecnología con el nombre dado, sin distinguir mayúsculas de minúsculas.
     */
    Mono<Boolean> existsByNombre(String nombre);

    /**
     * Busca en una sola consulta las tecnologías con los ids dados; los que no existen se omiten.
     */
    Flux<Tecnologia> findAllByIds(List<Long> ids);

    /**
     * Elimina en una sola sentencia y transacción las tecnologías con los ids dados; los que no existen se ignoran.
     */
    Mono<Void> deleteAllByIds(List<Long> ids);
}
