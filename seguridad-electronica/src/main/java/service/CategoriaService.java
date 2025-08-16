package com.tienda.seguridadelectronica.service;

import com.tienda.seguridadelectronica.model.Categoria;
import com.tienda.seguridadelectronica.repository.CategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    @Autowired
    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    // Obtener todas las categorías
    public Flux<Categoria> obtenerTodas() {
        return categoriaRepository.findAll();
    }

    // Obtener solo categorías activas
    public Flux<Categoria> obtenerActivas() {
        return categoriaRepository.findAllActiveOrderByNombre();
    }

    // Obtener por ID
    public Mono<Categoria> obtenerPorId(Long id) {
        return categoriaRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Categoría no encontrada con ID: " + id)));
    }

    // Buscar por nombre
    public Flux<Categoria> buscarPorNombre(String nombre) {
        return categoriaRepository.findByNombreContainingIgnoreCase(nombre);
    }

    // Crear nueva categoría
    public Mono<Categoria> crear(Categoria categoria) {
        return validarNombreUnico(categoria.nombre(), null)
                .then(categoriaRepository.save(Categoria.crear(categoria.nombre(), categoria.descripcion())));
    }

    // Actualizar categoría existente
    public Mono<Categoria> actualizar(Long id, Categoria categoria) {
        return categoriaRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Categoría no encontrada con ID: " + id)))
                .flatMap(categoriaExistente -> validarNombreUnico(categoria.nombre(), id)
                        .then(Mono.just(categoriaExistente.actualizar(
                                categoria.nombre(),
                                categoria.descripcion(),
                                categoria.activo() != null ? categoria.activo() : true
                        ))))
                .flatMap(categoriaRepository::save);
    }

    // Eliminar categoría (lógicamente)
    public Mono<Categoria> eliminar(Long id) {
        return categoriaRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Categoría no encontrada con ID: " + id)))
                .flatMap(categoria -> categoriaRepository.save(
                        categoria.actualizar(categoria.nombre(), categoria.descripcion(), false)))
                .then(obtenerPorId(id));
    }

    // Eliminar físicamente
    public Mono<Void> eliminarFisicamente(Long id) {
        return categoriaRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Categoría no encontrada con ID: " + id)))
                .then(categoriaRepository.deleteById(id));
    }

    // Validar que el nombre sea único
    private Mono<Void> validarNombreUnico(String nombre, Long id) {
        Long idParaValidar = id != null ? id : 0L;
        return categoriaRepository.countByNombreIgnoreCaseAndIdNot(nombre, idParaValidar)
                .flatMap(count -> {
                    if (count > 0) {
                        return Mono.error(new RuntimeException("Ya existe una categoría con el nombre: " + nombre));
                    }
                    return Mono.empty();
                });
    }
}