package com.munozr.panaderiaypasteleria.dao;

import com.munozr.panaderiaypasteleria.database.PanaderiaDatabase;
import com.munozr.panaderiaypasteleria.model.Pan;
import com.munozr.panaderiaypasteleria.model.Pastel;
import com.munozr.panaderiaypasteleria.model.Producto;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Persiste toda la jerarquía Producto (Pan y Pastel) en una única tabla "productos",
 * usando la columna "tipo" como discriminador.
 */
public class PanaderiaDaoImpl implements PanaderiaDao {

    private static final String COLUMNAS =
            "id, tipo, precio, descripcion, esVegano, stock, esIntegral, tipoPan, tieneRelleno, sabor";

    private static final String SELECT = "SELECT " + COLUMNAS + " FROM productos ORDER BY id";

    private static final String SELECT_ID = "SELECT " + COLUMNAS + " FROM productos WHERE id = ?";

    private static final String CREATE = "INSERT INTO productos "
            + "(tipo, precio, descripcion, esVegano, stock, esIntegral, tipoPan, tieneRelleno, sabor) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE = "UPDATE productos SET "
            + "tipo = ?, precio = ?, descripcion = ?, esVegano = ?, stock = ?, "
            + "esIntegral = ?, tipoPan = ?, tieneRelleno = ?, sabor = ? "
            + "WHERE id = ?";

    private static final String DELETE = "DELETE FROM productos WHERE id = ?";

    @Override
    public List<Producto> obtenerListaProductos() throws IOException {
        List<Producto> productos = new ArrayList<>();

        try (Connection con = PanaderiaDatabase.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SELECT);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        } catch (SQLException e) {
            throw new IOException("Error al listar los productos: " + e.getMessage(), e);
        }
        return productos;
    }

    @Override
    public Producto obtenerProductoPorId(Long id) throws IOException {
        try (Connection con = PanaderiaDatabase.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SELECT_ID)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearProducto(rs) : null;
            }
        } catch (SQLException e) {
            throw new IOException("Error al buscar el producto " + id + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void crearProducto(Producto producto) throws IOException {
        try (Connection con = PanaderiaDatabase.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(CREATE, new String[]{"ID"})) {

            asignarParametros(ps, producto);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    producto.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new IOException("Error al crear el producto: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizarProducto(Long id, Producto producto) throws IOException {
        try (Connection con = PanaderiaDatabase.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(UPDATE)) {

            asignarParametros(ps, producto);
            ps.setLong(10, id);

            if (ps.executeUpdate() == 0) {
                throw new IOException("No existe un producto con ID " + id + ".");
            }
            producto.setId(id);
        } catch (SQLException ex) {
            throw new IOException("Error al actualizar el producto " + id + ": " + ex.getMessage(), ex);
        }
    }

    @Override
    public void eliminarProductoPorId(Long id) throws IOException {
        try (Connection con = PanaderiaDatabase.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(DELETE)) {

            ps.setLong(1, id);
            if (ps.executeUpdate() == 0) {
                throw new IOException("No existe un producto con ID " + id + ".");
            }
        } catch (SQLException ex) {
            throw new IOException("Error al eliminar el producto " + id + ": " + ex.getMessage(), ex);
        }
    }

    private void asignarParametros(PreparedStatement ps, Producto producto) throws IOException, SQLException {
        if (producto == null) {
            throw new IOException("ERROR: Producto nulo");
        }

        ps.setString(1, producto.getTipo());
        ps.setDouble(2, producto.getPrecio());
        ps.setString(3, producto.getDescripcion());
        ps.setInt(4, producto.getEsVegano() ? 1 : 0);
        ps.setInt(5, producto.getStock());

        if (producto instanceof Pan) {
            Pan pan = (Pan) producto;
            ps.setInt(6, pan.getEsIntegral() ? 1 : 0);
            ps.setString(7, pan.getTipoPan());
            ps.setNull(8, Types.NUMERIC);
            ps.setNull(9, Types.VARCHAR);
        } else if (producto instanceof Pastel) {
            Pastel pastel = (Pastel) producto;
            ps.setNull(6, Types.NUMERIC);
            ps.setNull(7, Types.VARCHAR);
            ps.setInt(8, pastel.getTieneRelleno() ? 1 : 0);
            ps.setString(9, pastel.getSabor());
        } else {
            throw new IOException("Tipo de producto no soportado: " + producto.getClass().getSimpleName());
        }
    }

    private Producto mapearProducto(ResultSet rs) throws SQLException, IOException {
        String tipo = rs.getString("tipo");
        Producto producto;

        if (Pan.TIPO.equals(tipo)) {
            Pan pan = new Pan();
            pan.setEsIntegral(rs.getInt("esIntegral") == 1);
            pan.setTipoPan(rs.getString("tipoPan"));
            producto = pan;
        } else if (Pastel.TIPO.equals(tipo)) {
            Pastel pastel = new Pastel();
            pastel.setTieneRelleno(rs.getInt("tieneRelleno") == 1);
            pastel.setSabor(rs.getString("sabor"));
            producto = pastel;
        } else {
            throw new SQLException("Tipo de producto desconocido en la base de datos: " + tipo);
        }

        producto.setId(rs.getLong("id"));
        producto.setPrecio(rs.getDouble("precio"));
        producto.setDescripcion(rs.getString("descripcion"));
        producto.setEsVegano(rs.getInt("esVegano") == 1);
        producto.setStock(rs.getInt("stock"));
        return producto;
    }
}
