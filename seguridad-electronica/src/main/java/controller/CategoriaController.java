package com.tienda.seguridadelectronica.controller;

import com.tienda.seguridadelectronica.model.Categoria;
import com.tienda.seguridadelectronica.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/categorias")
@CrossOrigin(origins = "*")
public class CategoriaController {

    private final CategoriaService categoriaService;

    @Autowired
    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    // GET /api/categorias - Obtener todas las categorías
    @GetMapping
    public Flux<Categoria> obtenerTodas() {
        return categoriaService.obtenerTodas();
    }

    // GET /api/categorias/activas - Obtener solo categorías activas
    @GetMapping("/activas")
    public Flux<Categoria> obtenerActivas() {
        return categoriaService.obtenerActivas();
    }

    // GET /api/categorias/{id} - Obtener categoría por ID
    @GetMapping("/{id}")
    public Mono<ResponseEntity<Categoria>> obtenerPorId(@PathVariable Long id) {
        return categoriaService.obtenerPorId(id)
                .map(categoria -> ResponseEntity.ok(categoria))
                .onErrorReturn(ResponseEntity.notFound().build());
    }

    // GET /api/categorias/buscar?nombre={nombre} - Buscar por nombre
    @GetMapping("/buscar")
    public Flux<Categoria> buscarPorNombre(@RequestParam String nombre) {
        return categoriaService.buscarPorNombre(nombre);
    }

    // POST /api/categorias - Crear nueva categoría
    @PostMapping
    public Mono<ResponseEntity<Categoria>> crear(@Valid @RequestBody Categoria categoria) {
        return categoriaService.crear(categoria)
                .map(categoriaCreada -> ResponseEntity.status(HttpStatus.CREATED).body(categoriaCreada))
                .onErrorReturn(ResponseEntity.badRequest().build());
    }

    // PUT /api/categorias/{id} - Actualizar categoría existente
    @PutMapping("/{id}")
    public Mono<ResponseEntity<Categoria>> actualizar(@PathVariable Long id,
                                                      @Valid @RequestBody Categoria categoria) {
        return categoriaService.actualizar(id, categoria)
                .map(categoriaActualizada -> ResponseEntity.ok(categoriaActualizada))
                .onErrorReturn(ResponseEntity.badRequest().build());
    }

    // DELETE /api/categorias/{id} - Eliminar categoría (lógicamente)
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> eliminar(@PathVariable Long id) {
        return categoriaService.eliminar(id)
                .then(Mono.just(ResponseEntity.ok().<Void>build()))
                .onErrorReturn(ResponseEntity.notFound().build());
    }

    // DELETE /api/categorias/{id}/fisico - Eliminar físicamente
    @DeleteMapping("/{id}/fisico")
    public Mono<ResponseEntity<Void>> eliminarFisicamente(@PathVariable Long id) {
        return categoriaService.eliminarFisicamente(id)
                .then(Mono.just(ResponseEntity.ok().<Void>build()))
                .onErrorReturn(ResponseEntity.notFound().build());
    }
}