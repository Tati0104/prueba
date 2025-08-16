package com.tienda.seguridadelectronica.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Table("ventas")
public record Venta(
        @Id Long id,

        @NotBlank(message = "El nombre del cliente es obligatorio")
        @Size(max = 200, message = "El nombre no puede exceder 200 caracteres")
        String clienteNombre,

        @Email(message = "El email debe tener un formato válido")
        @Size(max = 150, message = "El email no puede exceder 150 caracteres")
        String clienteEmail,

        @Size(max = 20, message = "El teléfono no puede exceder 20 caracteres")
        String clienteTelefono,

        @NotNull(message = "El total es obligatorio")
        @DecimalMin(value = "0.01", message = "El total debe ser mayor a 0")
        @Digits(integer = 8, fraction = 2, message = "El total debe tener máximo 8 dígitos enteros y 2 decimales")
        BigDecimal total,

        LocalDateTime fechaVenta,

        @NotNull(message = "El estado es obligatorio")
        EstadoVenta estado
) {
    // Enum para estados de venta
    public enum EstadoVenta {
        PENDIENTE, COMPLETADA, CANCELADA
    }

    // Constructor para crear nueva venta
    public static Venta crear(String clienteNombre, String clienteEmail,
            String clienteTelefono, BigDecimal total) {
        return new Venta(null, clienteNombre, clienteEmail, clienteTelefono,
                total, LocalDateTime.now(), EstadoVenta.PENDIENTE);
    }

    // Constructor para actualizar estado de venta
    public Venta cambiarEstado(EstadoVenta nuevoEstado) {
        return new Venta(this.id, this.clienteNombre, this.clienteEmail,
                this.clienteTelefono, this.total, this.fechaVenta, nuevoEstado);
    }
}