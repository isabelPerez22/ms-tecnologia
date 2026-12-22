package com.onclass.tecnologia.infrastructure.adapters.persistence.repository;

import com.onclass.tecnologia.infrastructure.adapters.persistence.entity.TecnologiaEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Mono;

public interface TecnologiaRepository extends R2dbcRepository<TecnologiaEntity, Long> {

    Mono<Boolean> existsByNombreIgnoreCase(String nombre);
}
