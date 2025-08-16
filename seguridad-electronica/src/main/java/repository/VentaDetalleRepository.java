package com.tienda.seguridadelectronica.repository;

import com.tienda.seguridadelectronica.model.VentaDetalle;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface VentaDetalleRepository extends R2dbcRepository<VentaDetalle, Long> {

    // Buscar detalles por venta
    Flux<VentaDetalle> findByVentaId(Long ventaId);

    // Buscar detalles por producto
    Flux<VentaDetalle> findByProductoId(Long productoId);

    // Obtener detalles con información del producto
    @Query("SELECT vd.*, p.nombre as producto_nombre, p.marca, p.modelo FROM venta_detalles vd " +
            "JOIN productos p ON vd.producto_id = p.id WHERE vd.venta_id = :ventaId")
    Flux<VentaDetalle> findByVentaIdWithProductoInfo(Long ventaId);

    // Calcular total de una venta específica
    @Query("SELECT COALESCE(SUM(subtotal), 0) FROM venta_detalles WHERE venta_id = :ventaId")
    Mono<java.math.BigDecimal> calcularTotalVenta(Long ventaId);

    // Eliminar todos los detalles de una venta
    Mono<Void> deleteByVentaId(Long ventaId);
}