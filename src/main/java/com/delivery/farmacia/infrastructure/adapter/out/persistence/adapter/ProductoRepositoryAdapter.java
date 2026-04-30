package com.delivery.farmacia.infrastructure.adapter.out.persistence.adapter;

import com.delivery.farmacia.domain.model.Producto;
import com.delivery.farmacia.domain.model.valueobjects.CategoriaProducto;
import com.delivery.farmacia.domain.model.valueobjects.ProductoId;
import com.delivery.farmacia.domain.model.valueobjects.ProveedorId;
import com.delivery.farmacia.domain.repository.ProductoRepository;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.repository.ProductoJpaRepository;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.mapper.ProductoJpaMapper;
import com.delivery.farmacia.shared.annotation.Adapter;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Adapter
public class ProductoRepositoryAdapter implements ProductoRepository {

    private final ProductoJpaRepository jpaRepository;
    private final ProductoJpaMapper mapper;

    public ProductoRepositoryAdapter(ProductoJpaRepository jpaRepository,
                                      ProductoJpaMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper        = mapper;
    }

    @Override
    public Producto save(Producto producto) {
        var entity    = mapper.toJpaEntity(producto);
        var saved     = jpaRepository.save(entity);
        return mapper.toDomainModel(saved);
    }

    @Override
    public Optional<Producto> findById(ProductoId id) {
        return jpaRepository.findById(id.value()).map(mapper::toDomainModel);
    }

    @Override
    public Optional<Producto> findByCodigoBarras(String codigoBarras) {
        return jpaRepository.findByCodigoBarras(codigoBarras).map(mapper::toDomainModel);
    }

    @Override
    public List<Producto> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomainModel).toList();
    }

    @Override
    public List<Producto> findByCategoria(CategoriaProducto categoria) {
        return jpaRepository.findByCategoria(categoria).stream()
                .map(mapper::toDomainModel).toList();
    }

    @Override
    public List<Producto> findByProveedorId(ProveedorId proveedorId) {
        return jpaRepository.findByProveedorId(proveedorId.value()).stream()
                .map(mapper::toDomainModel).toList();
    }

    @Override
    public List<Producto> findActivos() {
        return jpaRepository.findByActivoTrue().stream()
                .map(mapper::toDomainModel).toList();
    }

    @Override
    public List<Producto> findConStockBajo() {
        return jpaRepository.findConStockBajo().stream()
                .map(mapper::toDomainModel).toList();
    }

    @Override
    public List<Producto> findProximosAVencer(int dias) {
        LocalDate fechaLimite = LocalDate.now().plusDays(dias);
        return jpaRepository.findProximosAVencer(fechaLimite).stream()
                .map(mapper::toDomainModel).toList();
    }

    @Override
    public List<Producto> buscarPorNombre(String nombre) {
        return jpaRepository.buscarPorNombre(nombre).stream()
                .map(mapper::toDomainModel).toList();
    }

    @Override
    public void delete(ProductoId id) {
        jpaRepository.deleteById(id.value());
    }

    @Override
    public boolean existsByCodigoBarras(String codigoBarras) {
        return jpaRepository.existsByCodigoBarras(codigoBarras);
    }

    @Override
    public boolean existsByNombre(String nombre) {
        return jpaRepository.existsByNombre(nombre);
    }
}
