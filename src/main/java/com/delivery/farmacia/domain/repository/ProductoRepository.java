package com.delivery.farmacia.domain.repository;

import com.delivery.farmacia.domain.model.Producto;
import com.delivery.farmacia.domain.model.valueobjects.CategoriaProducto;
import com.delivery.farmacia.domain.model.valueobjects.ProductoId;
import com.delivery.farmacia.domain.model.valueobjects.ProveedorId;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository {

    Producto save(Producto producto);

    Optional<Producto> findById(ProductoId id);

    Optional<Producto> findByCodigoBarras(String codigoBarras);

    List<Producto> findAll();

    List<Producto> findByCategoria(CategoriaProducto categoria);

    List<Producto> findByProveedorId(ProveedorId proveedorId);

    List<Producto> findActivos();

    List<Producto> findConStockBajo();

    List<Producto> findProximosAVencer(int dias);

    List<Producto> buscarPorNombre(String nombre);

    void delete(ProductoId id);

    boolean existsByCodigoBarras(String codigoBarras);

    boolean existsByNombre(String nombre);
}
