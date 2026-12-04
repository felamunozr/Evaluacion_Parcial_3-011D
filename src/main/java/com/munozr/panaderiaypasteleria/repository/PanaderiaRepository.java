package com.munozr.panaderiaypasteleria.repository;

import com.munozr.panaderiaypasteleria.model.Producto;

import java.io.IOException;
import java.util.List;

public interface PanaderiaRepository {
    List<Producto> obtenerListaProductos() throws IOException;
    Producto obtenerProductoPorId(Long id) throws IOException;

    void crearProducto(Producto producto) throws IOException;
    void actualizarProducto(Long id, Producto producto) throws IOException;
    void eliminarProductoPorId(Long id) throws IOException;
}
