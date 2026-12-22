package com.onclass.tecnologia.infrastructure.adapters.persistence.adapter;

import com.onclass.tecnologia.domain.enums.TechnicalMessage;
import com.onclass.tecnologia.domain.exception.BusinessException;
import com.onclass.tecnologia.domain.model.Tecnologia;
import com.onclass.tecnologia.domain.spi.TecnologiaPersistencePort;
import com.onclass.tecnologia.infrastructure.adapters.persistence.mapper.TecnologiaEntityMapper;
import com.onclass.tecnologia.infrastructure.adapters.persistence.repository.TecnologiaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class TecnologiaPersistenceAdapter implements TecnologiaPersistencePort {

    private final TecnologiaRepository tecnologiaRepository;
    private final TecnologiaEntityMapper tecnologiaEntityMapper;

    @Override
    public Mono<Tecnologia> save(Tecnologia tecnologia) {
        return tecnologiaRepository.save(tecnologiaEntityMapper.toEntity(tecnologia))
                .map(tecnologiaEntityMapper::toModel)
                .onErrorMap(DuplicateKeyException.class, this::aNombreDuplicado);
    }

    @Override
    public Mono<Boolean> existsByNombre(String nombre) {
        return tecnologiaRepository.existsByNombreIgnoreCase(nombre);
    }

    @Override
    public Flux<Tecnologia> findAllByIds(List<Long> ids) {
        return tecnologiaRepository.findAllById(ids)
                .map(tecnologiaEntityMapper::toModel);
    }

    @Override
    public Mono<Void> deleteAllByIds(List<Long> ids) {
        return tecnologiaRepository.deleteAllById(ids);
    }

    private BusinessException aNombreDuplicado(DuplicateKeyException error) {
        log.warn("La base de datos rechazó una tecnología con nombre duplicado", error);
        return new BusinessException(TechnicalMessage.TECNOLOGIA_ALREADY_EXISTS);
    }
}
