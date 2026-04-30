package com.delivery.farmacia.application.port.in;

import com.delivery.farmacia.application.dto.response.ProductoResponse;

import java.util.List;
import java.util.UUID;

public interface BuscarProductoUseCase {
    ProductoResponse buscarPorId(UUID id);
    ProductoResponse buscarPorCodigoBarras(String codigoBarras);
    List<ProductoResponse> listarTodos();
    List<ProductoResponse> listarActivos();
    List<ProductoResponse> listarConStockBajo();
    List<ProductoResponse> listarProximosAVencer(int dias);
    List<ProductoResponse> buscarPorNombre(String nombre);
}
