// src/main/java/com/tienda/seguridadelectronica/service/VentaService.java
package com.tienda.seguridadelectronica.service;

import com.tienda.seguridadelectronica.model.Venta;
import com.tienda.seguridadelectronica.model.VentaDetalle;
import com.tienda.seguridadelectronica.repository.VentaRepository;
import com.tienda.seguridadelectronica.repository.VentaDetalleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class VentaService {

    private final VentaRepository ventaRepository;
    private final VentaDetalleRepository ventaDetalleRepository;
    private final ProductoService productoService;

    @Autowired
    public VentaService(VentaRepository ventaRepository,
                        VentaDetalleRepository ventaDetalleRepository,
                        ProductoService productoService) {
        this.ventaRepository = ventaRepository;
        this.ventaDetalleRepository = ventaDetalleRepository;
        this.productoService = productoService;
    }

    // Obtener todas las ventas
    public Flux<Venta> obtenerTodas() {
        return ventaRepository.findAll();
    }

    // Obtener por ID
    public Mono<Venta> obtenerPorId(Long id) {
        return ventaRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Venta no encontrada con ID: " + id)));
    }

    // Buscar por cliente
    public Flux<Venta> buscarPorCliente(String clienteNombre) {
        return ventaRepository.findByClienteNombreContainingIgnoreCase(clienteNombre);
    }

    // Obtener por estado
    public Flux<Venta> obtenerPorEstado(Venta.EstadoVenta estado) {
        return ventaRepository.findByEstadoOrderByFechaVentaDesc(estado);
    }

    // Obtener ventas del día
    public Flux<Venta> obtenerVentasDelDia() {
        return ventaRepository.findVentasDelDia();
    }

    // Obtener últimas ventas
    public Flux<Venta> obtenerUltimasVentas(int limite) {
        return ventaRepository.findUltimasVentas(limite);
    }

    // Crear nueva venta con detalles
    public Mono<Venta> crearVentaCompleta(Venta venta, List<VentaDetalle> detalles) {
        // Validar que hay detalles
        if (detalles == null || detalles.isEmpty()) {
            return Mono.error(new RuntimeException("La venta debe tener al menos un detalle"));
        }

        // Calcular total basado en detalles
        BigDecimal totalCalculado = detalles.stream()
                .map(VentaDetalle::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Crear venta
        Venta ventaACrear = Venta.crear(
                venta.clienteNombre(),
                venta.clienteEmail(),
                venta.clienteTelefono(),
                totalCalculado
        );

        return ventaRepository.save(ventaACrear)
                .flatMap(ventaGuardada -> {
                    // Crear detalles y actualizar stock
                    Flux<VentaDetalle> detallesGuardados = Flux.fromIterable(detalles)
                            .flatMap(detalle -> {
                                // Validar stock y reducir
                                return productoService.reducirStock(detalle.productoId(), detalle.cantidad())
                                        .then(ventaDetalleRepository.save(
                                                VentaDetalle.crear(
                                                        ventaGuardada.id(),
                                                        detalle.productoId(),
                                                        detalle.cantidad(),
                                                        detalle.precioUnitario()
                                                )
                                        ));
                            });

                    return detallesGuardados.collectList()
                            .then(Mono.just(ventaGuardada));
                });
    }

    // Crear venta simple (sin detalles automáticos)
    public Mono<Venta> crear(Venta venta) {
        return ventaRepository.save(Venta.crear(
                venta.clienteNombre(),
                venta.clienteEmail(),
                venta.clienteTelefono(),
                venta.total()
        ));
    }

    // Cambiar estado de venta
    public Mono<Venta> cambiarEstado(Long id, Venta.EstadoVenta nuevoEstado) {
        return ventaRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Venta no encontrada con ID: " + id)))
                .flatMap(venta -> ventaRepository.save(venta.cambiarEstado(nuevoEstado)));
    }

    // Obtener detalles de una venta
    public Flux<VentaDetalle> obtenerDetallesVenta(Long ventaId) {
        return ventaDetalleRepository.findByVentaId(ventaId);
    }

    // Calcular total de ventas por estado
    public Mono<BigDecimal> calcularTotalPorEstado(Venta.EstadoVenta estado) {
        return ventaRepository.calcularTotalPorEstado(estado);
    }

    // Calcular total de ventas del mes actual
    public Mono<BigDecimal> calcularTotalMesActual() {
        return ventaRepository.calcularTotalVentasMesActual();
    }

    // Eliminar venta (solo si está pendiente)
    public Mono<Void> eliminar(Long id) {
        return ventaRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Venta no encontrada con ID: " + id)))
                .flatMap(venta -> {
                    if (venta.estado() == Venta.EstadoVenta.COMPLETADA) {
                        return Mono.error(new RuntimeException("No se puede eliminar una venta completada"));
                    }
                    // Eliminar detalles primero y restaurar stock
                    return ventaDetalleRepository.findByVentaId(id)
                            .flatMap(detalle ->
                                    productoService.obtenerPorId(detalle.productoId())
                                            .flatMap(producto ->
                                                    productoService.actualizarStock(
                                                            producto.id(),
                                                            producto.stock() + detalle.cantidad())))
                            .then(ventaDetalleRepository.deleteByVentaId(id))
                            .then(ventaRepository.deleteById(id));
                });
    }
}