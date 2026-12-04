package com.munozr.panaderiaypasteleria.repository;

import com.munozr.panaderiaypasteleria.dao.PanaderiaDao;
import com.munozr.panaderiaypasteleria.dao.PanaderiaDaoImpl;
import com.munozr.panaderiaypasteleria.model.Producto;

import java.io.IOException;
import java.util.List;

public class PanaderiaRepositoryImpl implements PanaderiaRepository{
    PanaderiaDao dao;

    public PanaderiaRepositoryImpl() {dao = new PanaderiaDaoImpl();}
    @Override
    public List<Producto> obtenerListaProductos() throws IOException {
        return dao.obtenerListaProductos();
    }

    @Override
    public Producto obtenerProductoPorId(Long id) throws IOException {
        return obtenerProductoPorId(id);
    }

    @Override
    public void crearProducto(Producto producto) throws IOException {
        dao.crearProducto(producto);
    }

    @Override
    public void actualizarProducto(Long id, Producto producto) throws IOException {
        dao.actualizarProducto(id, producto);
    }

    @Override
    public void eliminarProductoPorId(Long id) throws IOException {
        dao.eliminarProductoPorId(id);
    }
}
