package com.tienda.seguridadelectronica.repository;

import com.tienda.seguridadelectronica.model.Venta;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Repository
public interface VentaRepository extends R2dbcRepository<Venta, Long> {

    // Buscar ventas por cliente
    @Query("SELECT * FROM ventas WHERE LOWER(cliente_nombre) LIKE LOWER(CONCAT('%', :clienteNombre, '%')) ORDER BY fecha_venta DESC")
    Flux<Venta> findByClienteNombreContainingIgnoreCase(String clienteNombre);

    // Buscar ventas por email del cliente
    Flux<Venta> findByClienteEmailIgnoreCase(String clienteEmail);

    // Buscar ventas por estado
    Flux<Venta> findByEstadoOrderByFechaVentaDesc(Venta.EstadoVenta estado);

    // Buscar ventas en un rango de fechas
    @Query("SELECT * FROM ventas WHERE fecha_venta BETWEEN :fechaInicio AND :fechaFin ORDER BY fecha_venta DESC")
    Flux<Venta> findByFechaVentaBetweenOrderByFechaVentaDesc(LocalDateTime fechaInicio, LocalDateTime fechaFin);

    // Buscar ventas del día actual
    @Query("SELECT * FROM ventas WHERE DATE(fecha_venta) = CURDATE() ORDER BY fecha_venta DESC")
    Flux<Venta> findVentasDelDia();

    // Calcular total de ventas por estado
    @Query("SELECT COALESCE(SUM(total), 0) FROM ventas WHERE estado = :estado")
    Mono<BigDecimal> calcularTotalPorEstado(Venta.EstadoVenta estado);

    // Calcular total de ventas del mes actual
    @Query("SELECT COALESCE(SUM(total), 0) FROM ventas WHERE MONTH(fecha_venta) = MONTH(CURDATE()) " +
            "AND YEAR(fecha_venta) = YEAR(CURDATE()) AND estado = 'COMPLETADA'")
    Mono<BigDecimal> calcularTotalVentasMesActual();

    // Obtener las últimas N ventas
    @Query("SELECT * FROM ventas ORDER BY fecha_venta DESC LIMIT :limite")
    Flux<Venta> findUltimasVentas(int limite);
}