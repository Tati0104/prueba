package com.tienda.seguridadelectronica.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Table("venta_detalles")
public record VentaDetalle(
        @Id Long id,

        @NotNull(message = "La venta es obligatoria")
        Long ventaId,

        @NotNull(message = "El producto es obligatorio")
        Long productoId,

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser al menos 1")
        Integer cantidad,

        @NotNull(message = "El precio unitario es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio unitario debe ser mayor a 0")
        @Digits(integer = 8, fraction = 2)
        BigDecimal precioUnitario,

        @NotNull(message = "El subtotal es obligatorio")
        @DecimalMin(value = "0.01", message = "El subtotal debe ser mayor a 0")
        @Digits(integer = 10, fraction = 2)
        BigDecimal subtotal
) {
    // Constructor para crear nuevo detalle de venta
    public static VentaDetalle crear(Long ventaId, Long productoId,
            Integer cantidad, BigDecimal precioUnitario) {
        BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(cantidad));
        return new VentaDetalle(null, ventaId, productoId, cantidad,
                precioUnitario, subtotal);
    }
}