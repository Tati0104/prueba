package com.tienda.seguridadelectronica.controller;

import com.tienda.seguridadelectronica.model.Venta;
import com.tienda.seguridadelectronica.model.VentaDetalle;
import com.tienda.seguridadelectronica.service.VentaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/ventas")
@CrossOrigin(origins = "*")
public class VentaController {

    private final VentaService ventaService;

    @Autowired
    public VentaController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    // GET /api/ventas - Obtener todas las ventas
    @GetMapping
    public Flux<Venta> obtenerTodas() {
        return ventaService.obtenerTodas();
    }

    // GET /api/ventas/{id} - Obtener venta por ID
    @GetMapping("/{id}")
    public Mono<ResponseEntity<Venta>> obtenerPorId(@PathVariable Long id) {
        return ventaService.obtenerPorId(id)
                .map(venta -> ResponseEntity.ok(venta))
                .onErrorReturn(ResponseEntity.notFound().build());
    }

    // GET /api/ventas/{id}/detalles - Obtener detalles de una venta
    @GetMapping("/{id}/detalles")
    public Flux<VentaDetalle> obtenerDetallesVenta(@PathVariable Long id) {
        return ventaService.obtenerDetallesVenta(id);
    }

    // GET /api/ventas/cliente?nombre={nombre} - Buscar ventas por cliente
    @GetMapping("/cliente")
    public Flux<Venta> buscarPorCliente(@RequestParam String nombre) {
        return ventaService.buscarPorCliente(nombre);
    }

    // GET /api/ventas/estado/{estado} - Obtener ventas por estado
    @GetMapping("/estado/{estado}")
    public Flux<Venta> obtenerPorEstado(@PathVariable Venta.EstadoVenta estado) {
        return ventaService.obtenerPorEstado(estado);
    }

    // GET /api/ventas/hoy - Obtener ventas del día actual
    @GetMapping("/hoy")
    public Flux<Venta> obtenerVentasDelDia() {
        return ventaService.obtenerVentasDelDia();
    }

    // GET /api/ventas/ultimas?limite={limite} - Obtener últimas ventas
    @GetMapping("/ultimas")
    public Flux<Venta> obtenerUltimasVentas(@RequestParam(defaultValue = "10") int limite) {
        return ventaService.obtenerUltimasVentas(limite);
    }

    // GET /api/ventas/estadisticas/total-estado/{estado} - Total por estado
    @GetMapping("/estadisticas/total-estado/{estado}")
    public Mono<BigDecimal> calcularTotalPorEstado(@PathVariable Venta.EstadoVenta estado) {
        return ventaService.calcularTotalPorEstado(estado);
    }

    // GET /api/ventas/estadisticas/total-mes - Total del mes actual
    @GetMapping("/estadisticas/total-mes")
    public Mono<BigDecimal> calcularTotalMesActual() {
        return ventaService.calcularTotalMesActual();
    }

    // POST /api/ventas - Crear nueva venta simple
    @PostMapping
    public Mono<ResponseEntity<Venta>> crear(@Valid @RequestBody Venta venta) {
        return ventaService.crear(venta)
                .map(ventaCreada -> ResponseEntity.status(HttpStatus.CREATED).body(ventaCreada))
                .onErrorReturn(ResponseEntity.badRequest().build());
    }

    // POST /api/ventas/completa - Crear venta con detalles
    @PostMapping("/completa")
    public Mono<ResponseEntity<Venta>> crearVentaCompleta(@Valid @RequestBody VentaCompletaRequest request) {
        return ventaService.crearVentaCompleta(request.venta(), request.detalles())
                .map(ventaCreada -> ResponseEntity.status(HttpStatus.CREATED).body(ventaCreada))
                .onErrorReturn(ResponseEntity.badRequest().build());
    }

    // PATCH /api/ventas/{id}/estado - Cambiar estado de venta
    @PatchMapping("/{id}/estado")
    public Mono<ResponseEntity<Venta>> cambiarEstado(@PathVariable Long id,
                                                     @RequestBody EstadoRequest estadoRequest) {
        return ventaService.cambiarEstado(id, estadoRequest.nuevoEstado())
                .map(ventaActualizada -> ResponseEntity.ok(ventaActualizada))
                .onErrorReturn(ResponseEntity.badRequest().build());
    }

    // DELETE /api/ventas/{id} - Eliminar venta
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> eliminar(@PathVariable Long id) {
        return ventaService.eliminar(id)
                .then(Mono.just(ResponseEntity.ok().<Void>build()))
                .onErrorReturn(ResponseEntity.badRequest().build());
    }

    // Records para las solicitudes
    public record VentaCompletaRequest(@Valid Venta venta, @Valid List<VentaDetalle> detalles) {}
    public record EstadoRequest(Venta.EstadoVenta nuevoEstado) {}
}