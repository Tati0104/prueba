package com.tienda.seguridadelectronica.controller;

import com.tienda.seguridadelectronica.model.Producto;
import com.tienda.seguridadelectronica.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*")
public class ProductoController {

    private final ProductoService productoService;

    @Autowired
    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // GET /api/productos - Obtener todos los productos
    @GetMapping
    public Flux<Producto> obtenerTodos() {
        return productoService.obtenerTodos();
    }

    // GET /api/productos/activos - Obtener solo productos activos
    @GetMapping("/activos")
    public Flux<Producto> obtenerActivos() {
        return productoService.obtenerActivos();
    }

    // GET /api/productos/disponibles - Obtener productos disponibles (stock > 0)
    @GetMapping("/disponibles")
    public Flux<Producto> obtenerDisponibles() {
        return productoService.obtenerDisponibles();
    }

    // GET /api/productos/{id} - Obtener producto por ID
    @GetMapping("/{id}")
    public Mono<ResponseEntity<Producto>> obtenerPorId(@PathVariable Long id) {
        return productoService.obtenerPorId(id)
                .map(producto -> ResponseEntity.ok(producto))
                .onErrorReturn(ResponseEntity.notFound().build());
    }

    // GET /api/productos/categoria/{categoriaId} - Obtener productos por categoría
    @GetMapping("/categoria/{categoriaId}")
    public Flux<Producto> obtenerPorCategoria(@PathVariable Long categoriaId) {
        return productoService.obtenerPorCategoria(categoriaId);
    }

    // GET /api/productos/buscar?nombre={nombre} - Buscar por nombre
    @GetMapping("/buscar")
    public Flux<Producto> buscarPorNombre(@RequestParam String nombre) {
        return productoService.buscarPorNombre(nombre);
    }

    // GET /api/productos/marca/{marca} - Buscar por marca
    @GetMapping("/marca/{marca}")
    public Flux<Producto> buscarPorMarca(@PathVariable String marca) {
        return productoService.buscarPorMarca(marca);
    }

    // GET /api/productos/stock-bajo?minimo={minimo} - Productos con stock bajo
    @GetMapping("/stock-bajo")
    public Flux<Producto> obtenerConStockBajo(@RequestParam(defaultValue = "5") Integer minimo) {
        return productoService.obtenerConStockBajo(minimo);
    }

    // GET /api/productos/precio?min={min}&max={max} - Buscar por rango de precio
    @GetMapping("/precio")
    public Flux<Producto> buscarPorRangoPrecio(@RequestParam BigDecimal min,
                                               @RequestParam BigDecimal max) {
        return productoService.buscarPorRangoPrecio(min, max);
    }

    // POST /api/productos - Crear nuevo producto
    @PostMapping
    public Mono<ResponseEntity<Producto>> crear(@Valid @RequestBody Producto producto) {
        return productoService.crear(producto)
                .map(productoCreado -> ResponseEntity.status(HttpStatus.CREATED).body(productoCreado))
                .onErrorReturn(ResponseEntity.badRequest().build());
    }

    // PUT /api/productos/{id} - Actualizar producto existente
    @PutMapping("/{id}")
    public Mono<ResponseEntity<Producto>> actualizar(@PathVariable Long id,
                                                     @Valid @RequestBody Producto producto) {
        return productoService.actualizar(id, producto)
                .map(productoActualizado -> ResponseEntity.ok(productoActualizado))
                .onErrorReturn(ResponseEntity.badRequest().build());
    }

    // PATCH /api/productos/{id}/stock - Actualizar solo el stock
    @PatchMapping("/{id}/stock")
    public Mono<ResponseEntity<Producto>> actualizarStock(@PathVariable Long id,
                                                          @RequestBody StockRequest stockRequest) {
        return productoService.actualizarStock(id, stockRequest.nuevoStock())
                .map(productoActualizado -> ResponseEntity.ok(productoActualizado))
                .onErrorReturn(ResponseEntity.badRequest().build());
    }

    // DELETE /api/productos/{id} - Eliminar producto (lógicamente)
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> eliminar(@PathVariable Long id) {
        return productoService.eliminar(id)
                .then(Mono.just(ResponseEntity.ok().<Void>build()))
                .onErrorReturn(ResponseEntity.notFound().build());
    }

    // DELETE /api/productos/{id}/fisico - Eliminar físicamente
    @DeleteMapping("/{id}/fisico")
    public Mono<ResponseEntity<Void>> eliminarFisicamente(@PathVariable Long id) {
        return productoService.eliminarFisicamente(id)
                .then(Mono.just(ResponseEntity.ok().<Void>build()))
                .onErrorReturn(ResponseEntity.notFound().build());
    }

    // Record para la solicitud de actualización de stock
    public record StockRequest(Integer nuevoStock) {}
}