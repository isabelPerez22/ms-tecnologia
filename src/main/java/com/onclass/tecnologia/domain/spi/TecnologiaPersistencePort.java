package com.onclass.tecnologia.domain.spi;

import com.onclass.tecnologia.domain.model.Tecnologia;
import reactor.core.publisher.Mono;

public interface TecnologiaPersistencePort {

    Mono<Tecnologia> save(Tecnologia tecnologia);

    /**
     * Indica si ya existe una tecnología con el nombre dado, sin distinguir mayúsculas de minúsculas.
     */
    Mono<Boolean> existsByNombre(String nombre);
}
