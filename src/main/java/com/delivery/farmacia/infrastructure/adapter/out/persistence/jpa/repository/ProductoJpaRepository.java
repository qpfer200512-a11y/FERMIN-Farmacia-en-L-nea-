package com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.repository;

import com.delivery.farmacia.domain.model.valueobjects.CategoriaProducto;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity.ProductoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductoJpaRepository extends JpaRepository<ProductoJpaEntity, UUID> {

    Optional<ProductoJpaEntity> findByCodigoBarras(String codigoBarras);

    List<ProductoJpaEntity> findByCategoria(CategoriaProducto categoria);

    List<ProductoJpaEntity> findByProveedorId(UUID proveedorId);

    List<ProductoJpaEntity> findByActivoTrue();

    @Query("SELECT p FROM ProductoJpaEntity p WHERE p.activo = true AND p.stockActual <= p.stockMinimo")
    List<ProductoJpaEntity> findConStockBajo();

    @Query("SELECT p FROM ProductoJpaEntity p WHERE p.fechaVencimiento IS NOT NULL AND p.fechaVencimiento <= :fecha")
    List<ProductoJpaEntity> findProximosAVencer(@Param("fecha") LocalDate fecha);

    @Query("SELECT p FROM ProductoJpaEntity p WHERE LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))")
    List<ProductoJpaEntity> buscarPorNombre(@Param("nombre") String nombre);

    boolean existsByCodigoBarras(String codigoBarras);

    boolean existsByNombre(String nombre);
}
