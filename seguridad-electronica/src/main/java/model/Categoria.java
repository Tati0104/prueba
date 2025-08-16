package com.tienda.seguridadelectronica.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Table("categorias")
public record Categoria(
        @Id Long id,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
        String nombre,

        @Size(max = 500, message = "La descripción no puede exceder 500 caracteres")
        String descripcion,

        Boolean activo,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
) {
    // Constructor para crear nueva categoría
    public static Categoria crear(String nombre, String descripcion) {
        return new Categoria(null, nombre, descripcion, true,
                LocalDateTime.now(), LocalDateTime.now());
    }

    // Constructor para actualizar categoría existente
    public Categoria actualizar(String nombre, String descripcion, Boolean activo) {
        return new Categoria(this.id, nombre, descripcion, activo,
                this.fechaCreacion, LocalDateTime.now());
    }
}