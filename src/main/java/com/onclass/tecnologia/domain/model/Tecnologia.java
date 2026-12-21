package com.onclass.tecnologia.domain.model;

import lombok.Builder;

@Builder(toBuilder = true)
public record Tecnologia(Long id, String nombre, String descripcion) {

    public static final int LONGITUD_MAXIMA_NOMBRE = 50;
    public static final int LONGITUD_MAXIMA_DESCRIPCION = 90;
}
