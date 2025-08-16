package com.tienda.seguridadelectronica.repository;

import com.tienda.seguridadelectronica.model.Categoria;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface CategoriaRepository extends R2dbcRepository<Categoria, Long> {

    // Buscar por nombre (insensible a mayúsculas/minúsculas)
    @Query("SELECT * FROM categorias WHERE LOWER(nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))")
    Flux<Categoria> findByNombreContainingIgnoreCase(String nombre);

    // Buscar por nombre exacto
    Mono<Categoria> findByNombre(String nombre);

    // Buscar solo categorías activas
    Flux<Categoria> findByActivoTrue();

    // Verificar si existe una categoría con el nombre (para validación)
    @Query("SELECT COUNT(*) FROM categorias WHERE LOWER(nombre) = LOWER(:nombre) AND id != :id")
    Mono<Long> countByNombreIgnoreCaseAndIdNot(String nombre, Long id);

    // Buscar categorías activas ordenadas por nombre
    @Query("SELECT * FROM categorias WHERE activo = true ORDER BY nombre ASC")
    Flux<Categoria> findAllActiveOrderByNombre();
}