package com.onclass.tecnologia.infrastructure.entrypoints.mapper;

import com.onclass.tecnologia.domain.model.Tecnologia;
import com.onclass.tecnologia.infrastructure.entrypoints.dto.TecnologiaRequest;
import com.onclass.tecnologia.infrastructure.entrypoints.dto.TecnologiaResponse;
import com.onclass.tecnologia.infrastructure.entrypoints.dto.TecnologiaResumenResponse;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Stream;

@Component
public class TecnologiaDtoMapper {

    private static final String SEPARADOR_IDS = ",";
    private static final int CONSERVAR_VALORES_VACIOS = -1;

    public Tecnologia toModel(TecnologiaRequest request) {
        return Tecnologia.builder()
                .nombre(request.nombre())
                .descripcion(request.descripcion())
                .build();
    }

    public TecnologiaResponse toResponse(Tecnologia tecnologia) {
        return new TecnologiaResponse(tecnologia.id(), tecnologia.nombre(), tecnologia.descripcion());
    }

    public TecnologiaResumenResponse toResumenResponse(Tecnologia tecnologia) {
        return new TecnologiaResumenResponse(tecnologia.id(), tecnologia.nombre());
    }

    /**
     * Convierte "1,2,3" en ids. Un valor vacío o no numérico produce {@link NumberFormatException}.
     */
    public List<Long> toIds(String ids) {
        return Stream.of(ids.split(SEPARADOR_IDS, CONSERVAR_VALORES_VACIOS))
                .map(Long::valueOf)
                .toList();
    }
}
