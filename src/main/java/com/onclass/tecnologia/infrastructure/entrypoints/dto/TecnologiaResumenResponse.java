package com.onclass.tecnologia.infrastructure.entrypoints.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos básicos de una tecnología")
public record TecnologiaResumenResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Java") String nombre) {
}
