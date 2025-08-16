package com.tienda.seguridadelectronica.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Table("productos")
public record Producto(
        @Id Long id,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 200, message = "El nombre no puede exceder 200 caracteres")
        String nombre,

        @Size(max = 1000, message = "La descripción no puede exceder 1000 caracteres")
        String descripcion,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
        @Digits(integer = 8, fraction = 2, message = "El precio debe tener máximo 8 dígitos enteros y 2 decimales")
        BigDecimal precio,

        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stock,

        @NotNull(message = "La categoría es obligatoria")
        Long categoriaId,

        @Size(max = 100, message = "La marca no puede exceder 100 caracteres")
        String marca,

        @Size(max = 100, message = "El modelo no puede exceder 100 caracteres")
        String modelo,

        Boolean activo,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
) {
    // Constructor para crear nuevo producto
    public static Producto crear(String nombre, String descripcion, BigDecimal precio,
            Integer stock, Long categoriaId, String marca, String modelo) {
        return new Producto(null, nombre, descripcion, precio, stock, categoriaId,
                marca, modelo, true, LocalDateTime.now(), LocalDateTime.now());
    }

    // Constructor para actualizar producto existente
    public Producto actualizar(String nombre, String descripcion, BigDecimal precio,
            Integer stock, Long categoriaId, String marca, String modelo, Boolean activo) {
        return new Producto(this.id, nombre, descripcion, precio, stock, categoriaId,
                marca, modelo, activo, this.fechaCreacion, LocalDateTime.now());
    }

    // Método para actualizar solo el stock
    public Producto actualizarStock(Integer nuevoStock) {
        return new Producto(this.id, this.nombre, this.descripcion, this.precio,
                nuevoStock, this.categoriaId, this.marca, this.modelo, this.activo,
                this.fechaCreacion, LocalDateTime.now());
    }
}