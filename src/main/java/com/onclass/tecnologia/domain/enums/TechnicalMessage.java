package com.onclass.tecnologia.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TechnicalMessage {

    INVALID_REQUEST("TEC-400", "La solicitud no es válida", 400),
    TECNOLOGIA_ALREADY_EXISTS("TEC-409", "La tecnología ya existe", 409),
    INVALID_NOMBRE("TEC-400-1", "El nombre es obligatorio y máximo 50 caracteres", 400),
    INVALID_DESCRIPCION("TEC-400-2", "La descripción es obligatoria y máximo 90 caracteres", 400),
    INVALID_IDS("TEC-400-3", "El parámetro ids es obligatorio y solo admite números separados por comas", 400),
    TECNOLOGIA_NOT_FOUND("TEC-404", "Tecnología no encontrada", 404),
    INTERNAL_ERROR("TEC-500", "Error interno del servicio", 500);

    private final String code;
    private final String message;
    private final int httpStatus;
}
