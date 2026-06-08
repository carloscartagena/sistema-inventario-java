package com.carloscartagena.inventario.dao;

import com.carloscartagena.inventario.config.DatabaseConfig;
import com.carloscartagena.inventario.model.MovimientoInventario;
import com.carloscartagena.inventario.model.MovimientoInventario.TipoMovimiento;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para Movimientos de Inventario.
 * Registra movimientos en transacción atómica (actualiza stock + registra movimiento).
 *
 * @author Carlos Cartagena
 */
public class MovimientoDAO {

    private static final Logger logger = LoggerFactory.getLogger(MovimientoDAO.class);
    private final DatabaseConfig dbConfig;

    private static final String SQL_INSERT_MOVIMIENTO = """
            INSERT INTO movimientos_inventario (producto_id, tipo, cantidad, stock_anterior, stock_nuevo,
            motivo, referencia, usuario)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_UPDATE_STOCK =
            "UPDATE productos SET stock_actual = ? WHERE id = ?";

    private static final String SQL_GET_STOCK_ACTUAL =
            "SELECT stock_actual FROM productos WHERE id = ? FOR UPDATE";

    private static final String SQL_FIND_BY_PRODUCTO = """
            SELECT m.*, p.nombre as producto_nombre, p.codigo as producto_codigo
            FROM movimientos_inventario m
            JOIN productos p ON m.producto_id = p.id
            WHERE m.producto_id = ?
            ORDER BY m.fecha DESC
            """;

    private static final String SQL_FIND_BY_TIPO = """
            SELECT m.*, p.nombre as producto_nombre, p.codigo as producto_codigo
            FROM movimientos_inventario m
            JOIN productos p ON m.producto_id = p.id
            WHERE m.tipo = ?
            ORDER BY m.fecha DESC
            """;

    private static final String SQL_FIND_BY_FECHAS = """
            SELECT m.*, p.nombre as producto_nombre, p.codigo as producto_codigo
            FROM movimientos_inventario m
            JOIN productos p ON m.producto_id = p.id
            WHERE m.fecha BETWEEN ? AND ?
            ORDER BY m.fecha DESC
            """;

    private static final String SQL_FIND_ALL = """
            SELECT m.*, p.nombre as producto_nombre, p.codigo as producto_codigo
            FROM movimientos_inventario m
            JOIN productos p ON m.producto_id = p.id
            ORDER BY m.fecha DESC
            LIMIT 50
            """;

    public MovimientoDAO() {
        this.dbConfig = DatabaseConfig.getInstance();
    }

    /**
     * Registra un movimiento de inventario en una transacción atómica.
     * 1. Obtiene stock actual (con FOR UPDATE para bloqueo)
     * 2. Calcula nuevo stock
     * 3. Actualiza el stock del producto
     * 4. Registra el movimiento
     *
     * @param movimiento El movimiento a registrar
     * @return El movimiento con ID generado
     * @throws SQLException Si hay error en la transacción
     * @throws IllegalStateException Si no hay stock suficiente para SALIDA
     */
    public MovimientoInventario registrarMovimiento(MovimientoInventario movimiento) throws SQLException {
        Connection conn = null;
        try {
            conn = dbConfig.getConnection();
            conn.setAutoCommit(false);

            // 1. Obtener stock actual con bloqueo
            int stockActual;
            try (PreparedStatement stmtStock = conn.prepareStatement(SQL_GET_STOCK_ACTUAL)) {
                stmtStock.setInt(1, movimiento.getProductoId());
                try (ResultSet rs = stmtStock.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Producto no encontrado: ID " + movimiento.getProductoId());
                    }
                    stockActual = rs.getInt("stock_actual");
                }
            }

            // 2. Calcular nuevo stock según tipo de movimiento
            int nuevoStock = calcularNuevoStock(stockActual, movimiento.getTipo(), movimiento.getCantidad());

            // Validar que no quede stock negativo en SALIDA
            if (nuevoStock < 0) {
                throw new IllegalStateException(
                        String.format("Stock insuficiente. Disponible: %d, Solicitado: %d",
                                stockActual, movimiento.getCantidad()));
            }

            movimiento.setStockAnterior(stockActual);
            movimiento.setStockNuevo(nuevoStock);

            // 3. Actualizar stock del producto
            try (PreparedStatement stmtUpdate = conn.prepareStatement(SQL_UPDATE_STOCK)) {
                stmtUpdate.setInt(1, nuevoStock);
                stmtUpdate.setInt(2, movimiento.getProductoId());
                stmtUpdate.executeUpdate();
            }

            // 4. Registrar el movimiento
            try (PreparedStatement stmtMov = conn.prepareStatement(SQL_INSERT_MOVIMIENTO, Statement.RETURN_GENERATED_KEYS)) {
                stmtMov.setInt(1, movimiento.getProductoId());
                stmtMov.setString(2, movimiento.getTipo().name());
                stmtMov.setInt(3, movimiento.getCantidad());
                stmtMov.setInt(4, stockActual);
                stmtMov.setInt(5, nuevoStock);
                stmtMov.setString(6, movimiento.getMotivo());
                stmtMov.setString(7, movimiento.getReferencia());
                stmtMov.setString(8, movimiento.getUsuario());

                stmtMov.executeUpdate();
                try (ResultSet rs = stmtMov.getGeneratedKeys()) {
                    if (rs.next()) {
                        movimiento.setId(rs.getInt(1));
                    }
                }
            }

            conn.commit();
            logger.info("Movimiento registrado - Tipo: {}, Producto ID: {}, Cantidad: {}, Stock: {} -> {}",
                    movimiento.getTipo(), movimiento.getProductoId(), movimiento.getCantidad(),
                    stockActual, nuevoStock);

            return movimiento;

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                    logger.warn("Transacción revertida: {}", e.getMessage());
                } catch (SQLException rollbackEx) {
                    logger.error("Error al hacer rollback: {}", rollbackEx.getMessage());
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    logger.error("Error al cerrar conexión: {}", closeEx.getMessage());
                }
            }
        }
    }

    /**
     * Calcula el nuevo stock según el tipo de movimiento.
     */
    private int calcularNuevoStock(int stockActual, TipoMovimiento tipo, int cantidad) {
        return switch (tipo) {
            case ENTRADA, DEVOLUCION -> stockActual + cantidad;
            case SALIDA -> stockActual - cantidad;
            case AJUSTE -> stockActual + cantidad; // cantidad puede ser negativa para ajuste
        };
    }

    /**
     * Busca movimientos por producto.
     */
    public List<MovimientoInventario> findByProducto(int productoId) throws SQLException {
        List<MovimientoInventario> movimientos = new ArrayList<>();
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_PRODUCTO)) {

            stmt.setInt(1, productoId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    movimientos.add(mapResultSet(rs));
                }
            }
        }
        return movimientos;
    }

    /**
     * Busca movimientos por tipo.
     */
    public List<MovimientoInventario> findByTipo(TipoMovimiento tipo) throws SQLException {
        List<MovimientoInventario> movimientos = new ArrayList<>();
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_TIPO)) {

            stmt.setString(1, tipo.name());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    movimientos.add(mapResultSet(rs));
                }
            }
        }
        return movimientos;
    }

    /**
     * Busca movimientos entre dos fechas.
     */
    public List<MovimientoInventario> findByFechas(LocalDate fechaInicio, LocalDate fechaFin) throws SQLException {
        List<MovimientoInventario> movimientos = new ArrayList<>();
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_FECHAS)) {

            stmt.setTimestamp(1, Timestamp.valueOf(fechaInicio.atStartOfDay()));
            stmt.setTimestamp(2, Timestamp.valueOf(fechaFin.atTime(23, 59, 59)));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    movimientos.add(mapResultSet(rs));
                }
            }
        }
        return movimientos;
    }

    /**
     * Lista los últimos 50 movimientos.
     */
    public List<MovimientoInventario> findAll() throws SQLException {
        List<MovimientoInventario> movimientos = new ArrayList<>();
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                movimientos.add(mapResultSet(rs));
            }
        }
        return movimientos;
    }

    /**
     * Mapea un ResultSet a un MovimientoInventario.
     */
    private MovimientoInventario mapResultSet(ResultSet rs) throws SQLException {
        MovimientoInventario m = new MovimientoInventario();
        m.setId(rs.getInt("id"));
        m.setProductoId(rs.getInt("producto_id"));
        m.setTipo(TipoMovimiento.valueOf(rs.getString("tipo")));
        m.setCantidad(rs.getInt("cantidad"));
        m.setStockAnterior(rs.getInt("stock_anterior"));
        m.setStockNuevo(rs.getInt("stock_nuevo"));
        m.setMotivo(rs.getString("motivo"));
        m.setReferencia(rs.getString("referencia"));
        m.setUsuario(rs.getString("usuario"));
        m.setFecha(rs.getTimestamp("fecha") != null ?
                rs.getTimestamp("fecha").toLocalDateTime() : LocalDateTime.now());

        // Campos JOIN opcionales
        try {
            m.setProductoNombre(rs.getString("producto_nombre"));
            m.setProductoCodigo(rs.getString("producto_codigo"));
        } catch (SQLException ignored) {}

        return m;
    }
}
