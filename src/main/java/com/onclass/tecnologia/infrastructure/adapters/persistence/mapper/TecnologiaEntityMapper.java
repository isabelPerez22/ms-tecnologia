package com.onclass.tecnologia.infrastructure.adapters.persistence.mapper;

import com.onclass.tecnologia.domain.model.Tecnologia;
import com.onclass.tecnologia.infrastructure.adapters.persistence.entity.TecnologiaEntity;
import org.springframework.stereotype.Component;

@Component
public class TecnologiaEntityMapper {

    public TecnologiaEntity toEntity(Tecnologia tecnologia) {
        return new TecnologiaEntity(tecnologia.id(), tecnologia.nombre(), tecnologia.descripcion());
    }

    public Tecnologia toModel(TecnologiaEntity entity) {
        return Tecnologia.builder()
                .id(entity.id())
                .nombre(entity.nombre())
                .descripcion(entity.descripcion())
                .build();
    }
}
