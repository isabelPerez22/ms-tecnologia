package com.onclass.tecnologia.infrastructure.entrypoints.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Tecnología registrada")
public record TecnologiaResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Java") String nombre,
        @Schema(example = "Lenguaje de programación orientado a objetos") String descripcion) {
}
