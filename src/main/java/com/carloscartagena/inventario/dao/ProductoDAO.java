package com.carloscartagena.inventario.dao;

import com.carloscartagena.inventario.config.DatabaseConfig;
import com.carloscartagena.inventario.model.Producto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object para la entidad Producto.
 * CRUD completo + consultas especializadas de inventario.
 *
 * @author Carlos Cartagena
 */
public class ProductoDAO {

    private static final Logger logger = LoggerFactory.getLogger(ProductoDAO.class);
    private final DatabaseConfig dbConfig;

    private static final String SQL_INSERT = """
            INSERT INTO productos (codigo, nombre, descripcion, categoria_id, proveedor_id,
            precio_compra, precio_venta, stock_actual, stock_minimo, stock_maximo,
            ubicacion_almacen, unidad_medida)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_UPDATE = """
            UPDATE productos SET nombre=?, descripcion=?, categoria_id=?, proveedor_id=?,
            precio_compra=?, precio_venta=?, stock_minimo=?, stock_maximo=?,
            ubicacion_almacen=?, unidad_medida=?, activo=?
            WHERE id=?
            """;

    private static final String SQL_UPDATE_STOCK = "UPDATE productos SET stock_actual = ? WHERE id = ?";

    private static final String SQL_FIND_BY_ID = """
            SELECT p.*, c.nombre as categoria_nombre, pr.nombre as proveedor_nombre
            FROM productos p
            LEFT JOIN categorias c ON p.categoria_id = c.id
            LEFT JOIN proveedores pr ON p.proveedor_id = pr.id
            WHERE p.id = ?
            """;

    private static final String SQL_FIND_BY_CODIGO = """
            SELECT p.*, c.nombre as categoria_nombre, pr.nombre as proveedor_nombre
            FROM productos p
            LEFT JOIN categorias c ON p.categoria_id = c.id
            LEFT JOIN proveedores pr ON p.proveedor_id = pr.id
            WHERE p.codigo = ?
            """;

    private static final String SQL_FIND_ALL = """
            SELECT p.*, c.nombre as categoria_nombre, pr.nombre as proveedor_nombre
            FROM productos p
            LEFT JOIN categorias c ON p.categoria_id = c.id
            LEFT JOIN proveedores pr ON p.proveedor_id = pr.id
            WHERE p.activo = TRUE
            ORDER BY p.codigo
            """;

    private static final String SQL_FIND_BY_PROVEEDOR = """
            SELECT p.*, c.nombre as categoria_nombre, pr.nombre as proveedor_nombre
            FROM productos p
            LEFT JOIN categorias c ON p.categoria_id = c.id
            LEFT JOIN proveedores pr ON p.proveedor_id = pr.id
            WHERE p.proveedor_id = ? AND p.activo = TRUE
            ORDER BY p.nombre
            """;

    private static final String SQL_FIND_STOCK_BAJO = """
            SELECT p.*, c.nombre as categoria_nombre, pr.nombre as proveedor_nombre
            FROM productos p
            LEFT JOIN categorias c ON p.categoria_id = c.id
            LEFT JOIN proveedores pr ON p.proveedor_id = pr.id
            WHERE p.stock_actual <= p.stock_minimo AND p.activo = TRUE
            ORDER BY p.stock_actual ASC
            """;

    private static final String SQL_FIND_SOBRE_STOCK = """
            SELECT p.*, c.nombre as categoria_nombre, pr.nombre as proveedor_nombre
            FROM productos p
            LEFT JOIN categorias c ON p.categoria_id = c.id
            LEFT JOIN proveedores pr ON p.proveedor_id = pr.id
            WHERE p.stock_actual >= p.stock_maximo AND p.activo = TRUE
            ORDER BY p.stock_actual DESC
            """;

    private static final String SQL_VALOR_INVENTARIO =
            "SELECT SUM(precio_compra * stock_actual) as valor_total FROM productos WHERE activo = TRUE";

    private static final String SQL_DELETE = "UPDATE productos SET activo = FALSE WHERE id = ?";

    private static final String SQL_SEARCH = """
            SELECT p.*, c.nombre as categoria_nombre, pr.nombre as proveedor_nombre
            FROM productos p
            LEFT JOIN categorias c ON p.categoria_id = c.id
            LEFT JOIN proveedores pr ON p.proveedor_id = pr.id
            WHERE (p.codigo LIKE ? OR p.nombre LIKE ?) AND p.activo = TRUE
            ORDER BY p.nombre
            """;

    public ProductoDAO() {
        this.dbConfig = DatabaseConfig.getInstance();
    }

    /**
     * Inserta un nuevo producto.
     */
    public Producto crear(Producto producto) throws SQLException {
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, producto.getCodigo());
            stmt.setString(2, producto.getNombre());
            stmt.setString(3, producto.getDescripcion());
            stmt.setInt(4, producto.getCategoriaId());
            stmt.setInt(5, producto.getProveedorId());
            stmt.setBigDecimal(6, producto.getPrecioCompra());
            stmt.setBigDecimal(7, producto.getPrecioVenta());
            stmt.setInt(8, producto.getStockActual());
            stmt.setInt(9, producto.getStockMinimo());
            stmt.setInt(10, producto.getStockMaximo());
            stmt.setString(11, producto.getUbicacionAlmacen());
            stmt.setString(12, producto.getUnidadMedida());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        producto.setId(rs.getInt(1));
                    }
                }
            }
            logger.info("Producto creado: {} - {}", producto.getCodigo(), producto.getNombre());
            return producto;
        }
    }

    /**
     * Actualiza un producto existente.
     */
    public boolean actualizar(Producto producto) throws SQLException {
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE)) {

            stmt.setString(1, producto.getNombre());
            stmt.setString(2, producto.getDescripcion());
            stmt.setInt(3, producto.getCategoriaId());
            stmt.setInt(4, producto.getProveedorId());
            stmt.setBigDecimal(5, producto.getPrecioCompra());
            stmt.setBigDecimal(6, producto.getPrecioVenta());
            stmt.setInt(7, producto.getStockMinimo());
            stmt.setInt(8, producto.getStockMaximo());
            stmt.setString(9, producto.getUbicacionAlmacen());
            stmt.setString(10, producto.getUnidadMedida());
            stmt.setBoolean(11, producto.isActivo());
            stmt.setInt(12, producto.getId());

            boolean updated = stmt.executeUpdate() > 0;
            if (updated) {
                logger.info("Producto actualizado: {} - {}", producto.getCodigo(), producto.getNombre());
            }
            return updated;
        }
    }

    /**
     * Actualiza el stock de un producto.
     */
    public boolean actualizarStock(int productoId, int nuevoStock) throws SQLException {
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE_STOCK)) {

            stmt.setInt(1, nuevoStock);
            stmt.setInt(2, productoId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Busca un producto por su ID.
     */
    public Optional<Producto> findById(int id) throws SQLException {
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_ID)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Busca un producto por su código.
     */
    public Optional<Producto> findByCodigo(String codigo) throws SQLException {
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_CODIGO)) {

            stmt.setString(1, codigo);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Obtiene todos los productos activos.
     */
    public List<Producto> findAll() throws SQLException {
        List<Producto> productos = new ArrayList<>();
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                productos.add(mapResultSet(rs));
            }
        }
        return productos;
    }

    /**
     * Busca productos por proveedor.
     */
    public List<Producto> findByProveedor(int proveedorId) throws SQLException {
        List<Producto> productos = new ArrayList<>();
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_PROVEEDOR)) {

            stmt.setInt(1, proveedorId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    productos.add(mapResultSet(rs));
                }
            }
        }
        return productos;
    }

    /**
     * Encuentra productos con stock bajo (stock_actual <= stock_minimo).
     */
    public List<Producto> findStockBajo() throws SQLException {
        List<Producto> productos = new ArrayList<>();
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_STOCK_BAJO);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                productos.add(mapResultSet(rs));
            }
        }
        return productos;
    }

    /**
     * Encuentra productos con sobre-stock (stock_actual >= stock_maximo).
     */
    public List<Producto> findSobreStock() throws SQLException {
        List<Producto> productos = new ArrayList<>();
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_SOBRE_STOCK);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                productos.add(mapResultSet(rs));
            }
        }
        return productos;
    }

    /**
     * Calcula el valor total del inventario (precio_compra * stock_actual).
     */
    public BigDecimal getValorInventario() throws SQLException {
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_VALOR_INVENTARIO);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                BigDecimal valor = rs.getBigDecimal("valor_total");
                return valor != null ? valor : BigDecimal.ZERO;
            }
        }
        return BigDecimal.ZERO;
    }

    /**
     * Elimina lógicamente un producto.
     */
    public boolean eliminar(int id) throws SQLException {
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_DELETE)) {

            stmt.setInt(1, id);
            boolean deleted = stmt.executeUpdate() > 0;
            if (deleted) {
                logger.info("Producto eliminado (lógico) ID: {}", id);
            }
            return deleted;
        }
    }

    /**
     * Busca productos por código o nombre.
     */
    public List<Producto> buscar(String termino) throws SQLException {
        List<Producto> productos = new ArrayList<>();
        String searchTerm = "%" + termino + "%";
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_SEARCH)) {

            stmt.setString(1, searchTerm);
            stmt.setString(2, searchTerm);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    productos.add(mapResultSet(rs));
                }
            }
        }
        return productos;
    }

    /**
     * Mapea un ResultSet a un objeto Producto.
     */
    private Producto mapResultSet(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setId(rs.getInt("id"));
        p.setCodigo(rs.getString("codigo"));
        p.setNombre(rs.getString("nombre"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setCategoriaId(rs.getInt("categoria_id"));
        p.setProveedorId(rs.getInt("proveedor_id"));
        p.setPrecioCompra(rs.getBigDecimal("precio_compra"));
        p.setPrecioVenta(rs.getBigDecimal("precio_venta"));
        p.setStockActual(rs.getInt("stock_actual"));
        p.setStockMinimo(rs.getInt("stock_minimo"));
        p.setStockMaximo(rs.getInt("stock_maximo"));
        p.setUbicacionAlmacen(rs.getString("ubicacion_almacen"));
        p.setUnidadMedida(rs.getString("unidad_medida"));
        p.setActivo(rs.getBoolean("activo"));
        p.setFechaCreacion(rs.getTimestamp("fecha_creacion") != null ?
                rs.getTimestamp("fecha_creacion").toLocalDateTime() : null);
        p.setFechaActualizacion(rs.getTimestamp("fecha_actualizacion") != null ?
                rs.getTimestamp("fecha_actualizacion").toLocalDateTime() : null);

        // Campos JOIN opcionales
        try {
            p.setCategoriaNombre(rs.getString("categoria_nombre"));
            p.setProveedorNombre(rs.getString("proveedor_nombre"));
        } catch (SQLException ignored) {}

        return p;
    }
}
