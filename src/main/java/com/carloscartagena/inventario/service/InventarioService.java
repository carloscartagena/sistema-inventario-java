package com.carloscartagena.inventario.service;

import com.carloscartagena.inventario.dao.MovimientoDAO;
import com.carloscartagena.inventario.dao.ProductoDAO;
import com.carloscartagena.inventario.dao.ProveedorDAO;
import com.carloscartagena.inventario.model.AlertaStock;
import com.carloscartagena.inventario.model.AlertaStock.TipoAlerta;
import com.carloscartagena.inventario.model.MovimientoInventario;
import com.carloscartagena.inventario.model.MovimientoInventario.TipoMovimiento;
import com.carloscartagena.inventario.model.Producto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Capa de servicio para la gestión de inventario.
 * Contiene la lógica de negocio principal del sistema.
 *
 * @author Carlos Cartagena
 */
public class InventarioService {

    private static final Logger logger = LoggerFactory.getLogger(InventarioService.class);

    private final ProductoDAO productoDAO;
    private final ProveedorDAO proveedorDAO;
    private final MovimientoDAO movimientoDAO;

    public InventarioService() {
        this.productoDAO = new ProductoDAO();
        this.proveedorDAO = new ProveedorDAO();
        this.movimientoDAO = new MovimientoDAO();
    }

    /**
     * Registra una entrada de mercadería (compra a proveedor).
     *
     * @param productoId ID del producto
     * @param cantidad Cantidad a ingresar
     * @param motivo Motivo de la entrada
     * @param referencia Referencia (número de orden de compra)
     * @param usuario Usuario que realiza la operación
     * @return Movimiento registrado
     */
    public MovimientoInventario registrarEntrada(int productoId, int cantidad,
                                                  String motivo, String referencia, String usuario) throws SQLException {
        validarCantidadPositiva(cantidad);

        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setProductoId(productoId);
        movimiento.setTipo(TipoMovimiento.ENTRADA);
        movimiento.setCantidad(cantidad);
        movimiento.setMotivo(motivo != null ? motivo : "Entrada de mercadería");
        movimiento.setReferencia(referencia);
        movimiento.setUsuario(usuario != null ? usuario : "SISTEMA");

        MovimientoInventario resultado = movimientoDAO.registrarMovimiento(movimiento);
        logger.info("Entrada registrada - Producto ID: {}, Cantidad: {}, Usuario: {}",
                productoId, cantidad, usuario);
        return resultado;
    }

    /**
     * Registra una salida de mercadería (venta o despacho).
     *
     * @param productoId ID del producto
     * @param cantidad Cantidad a retirar
     * @param motivo Motivo de la salida
     * @param referencia Referencia (número de factura/venta)
     * @param usuario Usuario que realiza la operación
     * @return Movimiento registrado
     */
    public MovimientoInventario registrarSalida(int productoId, int cantidad,
                                                 String motivo, String referencia, String usuario) throws SQLException {
        validarCantidadPositiva(cantidad);

        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setProductoId(productoId);
        movimiento.setTipo(TipoMovimiento.SALIDA);
        movimiento.setCantidad(cantidad);
        movimiento.setMotivo(motivo != null ? motivo : "Salida de mercadería");
        movimiento.setReferencia(referencia);
        movimiento.setUsuario(usuario != null ? usuario : "SISTEMA");

        MovimientoInventario resultado = movimientoDAO.registrarMovimiento(movimiento);
        logger.info("Salida registrada - Producto ID: {}, Cantidad: {}, Usuario: {}",
                productoId, cantidad, usuario);
        return resultado;
    }

    /**
     * Realiza un ajuste de inventario (conteo físico).
     *
     * @param productoId ID del producto
     * @param cantidad Cantidad del ajuste (positiva o negativa)
     * @param motivo Motivo del ajuste
     * @param usuario Usuario que realiza la operación
     * @return Movimiento registrado
     */
    public MovimientoInventario ajustarInventario(int productoId, int cantidad,
                                                   String motivo, String usuario) throws SQLException {
        if (cantidad == 0) {
            throw new IllegalArgumentException("La cantidad del ajuste no puede ser cero");
        }

        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setProductoId(productoId);
        movimiento.setTipo(TipoMovimiento.AJUSTE);
        movimiento.setCantidad(cantidad);
        movimiento.setMotivo(motivo != null ? motivo : "Ajuste de inventario");
        movimiento.setReferencia("AJ-" + LocalDate.now().toString());
        movimiento.setUsuario(usuario != null ? usuario : "SISTEMA");

        MovimientoInventario resultado = movimientoDAO.registrarMovimiento(movimiento);
        logger.info("Ajuste registrado - Producto ID: {}, Cantidad: {}, Usuario: {}",
                productoId, cantidad, usuario);
        return resultado;
    }

    /**
     * Registra una devolución de producto.
     *
     * @param productoId ID del producto
     * @param cantidad Cantidad devuelta
     * @param motivo Motivo de la devolución
     * @param referencia Referencia (número de devolución)
     * @param usuario Usuario que realiza la operación
     * @return Movimiento registrado
     */
    public MovimientoInventario registrarDevolucion(int productoId, int cantidad,
                                                     String motivo, String referencia, String usuario) throws SQLException {
        validarCantidadPositiva(cantidad);

        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setProductoId(productoId);
        movimiento.setTipo(TipoMovimiento.DEVOLUCION);
        movimiento.setCantidad(cantidad);
        movimiento.setMotivo(motivo != null ? motivo : "Devolución de mercadería");
        movimiento.setReferencia(referencia);
        movimiento.setUsuario(usuario != null ? usuario : "SISTEMA");

        MovimientoInventario resultado = movimientoDAO.registrarMovimiento(movimiento);
        logger.info("Devolución registrada - Producto ID: {}, Cantidad: {}, Usuario: {}",
                productoId, cantidad, usuario);
        return resultado;
    }

    /**
     * Calcula el valor total del inventario.
     *
     * @return Valor total en Bs (Bolivianos)
     */
    public BigDecimal getValorTotalInventario() throws SQLException {
        return productoDAO.getValorInventario();
    }

    /**
     * Verifica alertas de stock en todos los productos.
     *
     * @return Lista de alertas activas
     */
    public List<AlertaStock> verificarAlertas() throws SQLException {
        List<AlertaStock> alertas = new ArrayList<>();

        // Verificar stock bajo
        List<Producto> stockBajo = productoDAO.findStockBajo();
        for (Producto producto : stockBajo) {
            TipoAlerta tipo = producto.getStockActual() == 0 ? TipoAlerta.SIN_STOCK : TipoAlerta.STOCK_BAJO;
            alertas.add(new AlertaStock(producto, tipo));
        }

        // Verificar sobre-stock
        List<Producto> sobreStock = productoDAO.findSobreStock();
        for (Producto producto : sobreStock) {
            alertas.add(new AlertaStock(producto, TipoAlerta.SOBRE_STOCK));
        }

        if (!alertas.isEmpty()) {
            logger.warn("Se detectaron {} alertas de stock", alertas.size());
        }

        return alertas;
    }

    /**
     * Obtiene los movimientos por rango de fechas.
     */
    public List<MovimientoInventario> getMovimientosPorFechas(LocalDate inicio, LocalDate fin) throws SQLException {
        return movimientoDAO.findByFechas(inicio, fin);
    }

    /**
     * Obtiene los movimientos de un producto específico.
     */
    public List<MovimientoInventario> getMovimientosPorProducto(int productoId) throws SQLException {
        return movimientoDAO.findByProducto(productoId);
    }

    /**
     * Obtiene los movimientos por tipo.
     */
    public List<MovimientoInventario> getMovimientosPorTipo(TipoMovimiento tipo) throws SQLException {
        return movimientoDAO.findByTipo(tipo);
    }

    /**
     * Obtiene todos los productos con stock bajo.
     */
    public List<Producto> getProductosStockBajo() throws SQLException {
        return productoDAO.findStockBajo();
    }

    /**
     * Obtiene todos los productos con sobre-stock.
     */
    public List<Producto> getProductosSobreStock() throws SQLException {
        return productoDAO.findSobreStock();
    }

    // === Métodos auxiliares ===

    private void validarCantidadPositiva(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
    }
}
