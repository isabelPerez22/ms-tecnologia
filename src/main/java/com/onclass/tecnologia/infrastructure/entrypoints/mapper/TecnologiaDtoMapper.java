package com.onclass.tecnologia.infrastructure.entrypoints.mapper;

import com.onclass.tecnologia.domain.model.Tecnologia;
import com.onclass.tecnologia.infrastructure.entrypoints.dto.TecnologiaRequest;
import com.onclass.tecnologia.infrastructure.entrypoints.dto.TecnologiaResponse;
import org.springframework.stereotype.Component;

@Component
public class TecnologiaDtoMapper {

    public Tecnologia toModel(TecnologiaRequest request) {
        return Tecnologia.builder()
                .nombre(request.nombre())
                .descripcion(request.descripcion())
                .build();
    }

    public TecnologiaResponse toResponse(Tecnologia tecnologia) {
        return new TecnologiaResponse(tecnologia.id(), tecnologia.nombre(), tecnologia.descripcion());
    }
}
