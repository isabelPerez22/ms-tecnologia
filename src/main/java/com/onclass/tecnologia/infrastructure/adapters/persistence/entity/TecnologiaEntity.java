package com.onclass.tecnologia.infrastructure.adapters.persistence.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("tecnologias")
public record TecnologiaEntity(@Id Long id, String nombre, String descripcion) {
}
