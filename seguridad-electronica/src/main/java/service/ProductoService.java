package com.tienda.seguridadelectronica.service;

import com.tienda.seguridadelectronica.model.Producto;
import com.tienda.seguridadelectronica.repository.ProductoRepository;
import com.tienda.seguridadelectronica.repository.CategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.math.BigDecimal;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    @Autowired
    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    // Obtener todos los productos
    public Flux<Producto> obtenerTodos() {
        return productoRepository.findAll();
    }

    // Obtener solo productos activos
    public Flux<Producto> obtenerActivos() {
        return productoRepository.findByActivoTrueOrderByNombreAsc();
    }

    // Obtener por ID
    public Mono<Producto> obtenerPorId(Long id) {
        return productoRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Producto no encontrado con ID: " + id)));
    }

    // Obtener productos por categoría
    public Flux<Producto> obtenerPorCategoria(Long categoriaId) {
        return productoRepository.findByCategoriaIdAndActivoTrue(categoriaId);
    }

    // Buscar por nombre
    public Flux<Producto> buscarPorNombre(String nombre) {
        return productoRepository.findByNombreContainingIgnoreCaseAndActivoTrue(nombre);
    }

    // Buscar por marca
    public Flux<Producto> buscarPorMarca(String marca) {
        return productoRepository.findByMarcaIgnoreCaseAndActivoTrue(marca);
    }

    // Obtener productos con stock bajo
    public Flux<Producto> obtenerConStockBajo(Integer stockMinimo) {
        return productoRepository.findProductosConStockBajo(stockMinimo);
    }

    // Buscar por rango de precio
    public Flux<Producto> buscarPorRangoPrecio(BigDecimal precioMin, BigDecimal precioMax) {
        return productoRepository.findByPrecioBetweenAndActivoTrueOrderByPrecioAsc(precioMin, precioMax);
    }

    // Obtener productos disponibles (stock > 0)
    public Flux<Producto> obtenerDisponibles() {
        return productoRepository.findProductosDisponibles();
    }

    // Crear nuevo producto
    public Mono<Producto> crear(Producto producto) {
        return validarCategoria(producto.categoriaId())
                .then(productoRepository.save(Producto.crear(
                        producto.nombre(),
                        producto.descripcion(),
                        producto.precio(),
                        producto.stock(),
                        producto.categoriaId(),
                        producto.marca(),
                        producto.modelo()
                )));
    }

    // Actualizar producto existente
    public Mono<Producto> actualizar(Long id, Producto producto) {
        return productoRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Producto no encontrado con ID: " + id)))
                .flatMap(productoExistente -> validarCategoria(producto.categoriaId())
                        .then(Mono.just(productoExistente.actualizar(
                                producto.nombre(),
                                producto.descripcion(),
                                producto.precio(),
                                producto.stock(),
                                producto.categoriaId(),
                                producto.marca(),
                                producto.modelo(),
                                producto.activo() != null ? producto.activo() : true
                        ))))
                .flatMap(productoRepository::save);
    }

    // Actualizar stock de un producto
    public Mono<Producto> actualizarStock(Long id, Integer nuevoStock) {
        return productoRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Producto no encontrado con ID: " + id)))
                .flatMap(producto -> {
                    if (nuevoStock < 0) {
                        return Mono.error(new RuntimeException("El stock no puede ser negativo"));
                    }
                    return productoRepository.save(producto.actualizarStock(nuevoStock));
                });
    }

    // Reducir stock (para ventas)
    public Mono<Producto> reducirStock(Long id, Integer cantidad) {
        return productoRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Producto no encontrado con ID: " + id)))
                .flatMap(producto -> {
                    if (producto.stock() < cantidad) {
                        return Mono.error(new RuntimeException("Stock insuficiente. Disponible: " + producto.stock()));
                    }
                    return productoRepository.save(producto.actualizarStock(producto.stock() - cantidad));
                });
    }

    // Eliminar producto (lógicamente)
    public Mono<Producto> eliminar(Long id) {
        return productoRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Producto no encontrado con ID: " + id)))
                .flatMap(producto -> productoRepository.save(
                        producto.actualizar(
                                producto.nombre(),
                                producto.descripcion(),
                                producto.precio(),
                                producto.stock(),
                                producto.categoriaId(),
                                producto.marca(),
                                producto.modelo(),
                                false
                        )))
                .then(obtenerPorId(id));
    }

    // Eliminar físicamente
    public Mono<Void> eliminarFisicamente(Long id) {
        return productoRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Producto no encontrado con ID: " + id)))
                .then(productoRepository.deleteById(id));
    }

    // Validar que la categoría existe
    private Mono<Void> validarCategoria(Long categoriaId) {
        return categoriaRepository.findById(categoriaId)
                .switchIfEmpty(Mono.error(new RuntimeException("Categoría no encontrada con ID: " + categoriaId)))
                .then();
    }
}