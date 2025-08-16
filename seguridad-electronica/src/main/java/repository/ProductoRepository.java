package com.tienda.seguridadelectronica.repository;

import com.tienda.seguridadelectronica.model.Producto;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.math.BigDecimal;

@Repository
public interface ProductoRepository extends R2dbcRepository<Producto, Long> {

    // Buscar por categoría
    Flux<Producto> findByCategoriaId(Long categoriaId);

    // Buscar productos activos por categoría
    Flux<Producto> findByCategoriaIdAndActivoTrue(Long categoriaId);

    // Buscar por nombre (insensible a mayúsculas/minúsculas)
    @Query("SELECT * FROM productos WHERE LOWER(nombre) LIKE LOWER(CONCAT('%', :nombre, '%')) AND activo = true")
    Flux<Producto> findByNombreContainingIgnoreCaseAndActivoTrue(String nombre);

    // Buscar por marca
    Flux<Producto> findByMarcaIgnoreCaseAndActivoTrue(String marca);

    // Buscar productos con stock bajo
    @Query("SELECT * FROM productos WHERE stock <= :stockMinimo AND activo = true ORDER BY stock ASC")
    Flux<Producto> findProductosConStockBajo(Integer stockMinimo);

    // Buscar productos en rango de precio
    @Query("SELECT * FROM productos WHERE precio BETWEEN :precioMin AND :precioMax AND activo = true ORDER BY precio ASC")
    Flux<Producto> findByPrecioBetweenAndActivoTrueOrderByPrecioAsc(BigDecimal precioMin, BigDecimal precioMax);

    // Buscar todos los productos activos
    Flux<Producto> findByActivoTrueOrderByNombreAsc();

    // Obtener productos con información de categoría
    @Query("SELECT p.*, c.nombre as categoria_nombre FROM productos p " +
            "JOIN categorias c ON p.categoria_id = c.id " +
            "WHERE p.activo = true ORDER BY p.nombre ASC")
    Flux<Producto> findAllWithCategoriaInfo();

    // Buscar productos disponibles (con stock > 0)
    @Query("SELECT * FROM productos WHERE stock > 0 AND activo = true ORDER BY nombre ASC")
    Flux<Producto> findProductosDisponibles();
}