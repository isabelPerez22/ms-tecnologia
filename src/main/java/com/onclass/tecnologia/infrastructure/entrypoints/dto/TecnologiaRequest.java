package com.onclass.tecnologia.infrastructure.entrypoints.dto;

import com.onclass.tecnologia.domain.model.Tecnologia;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos para registrar una tecnología")
public record TecnologiaRequest(
        @Schema(description = "Nombre único de la tecnología", example = "Java",
                maxLength = Tecnologia.LONGITUD_MAXIMA_NOMBRE, requiredMode = Schema.RequiredMode.REQUIRED)
        String nombre,
        @Schema(description = "Descripción de la tecnología", example = "Lenguaje de programación orientado a objetos",
                maxLength = Tecnologia.LONGITUD_MAXIMA_DESCRIPCION, requiredMode = Schema.RequiredMode.REQUIRED)
        String descripcion) {
}
