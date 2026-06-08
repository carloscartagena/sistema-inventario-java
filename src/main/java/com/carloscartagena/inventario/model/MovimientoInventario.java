package com.carloscartagena.inventario.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Modelo que representa un movimiento de inventario.
 * Tipos: ENTRADA, SALIDA, AJUSTE, DEVOLUCION
 *
 * @author Carlos Cartagena
 */
public class MovimientoInventario {

    public enum TipoMovimiento {
        ENTRADA, SALIDA, AJUSTE, DEVOLUCION
    }

    private int id;
    private int productoId;
    private String productoNombre;
    private String productoCodigo;
    private TipoMovimiento tipo;
    private int cantidad;
    private int stockAnterior;
    private int stockNuevo;
    private String motivo;
    private String referencia;
    private String usuario;
    private LocalDateTime fecha;

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public MovimientoInventario() {
        this.fecha = LocalDateTime.now();
        this.usuario = "SISTEMA";
    }

    public MovimientoInventario(int productoId, TipoMovimiento tipo, int cantidad,
                                int stockAnterior, int stockNuevo, String motivo) {
        this();
        this.productoId = productoId;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.stockAnterior = stockAnterior;
        this.stockNuevo = stockNuevo;
        this.motivo = motivo;
    }

    // === Métodos de utilidad ===

    public String getTipoDescripcion() {
        return switch (tipo) {
            case ENTRADA -> "Entrada de mercadería";
            case SALIDA -> "Salida de mercadería";
            case AJUSTE -> "Ajuste de inventario";
            case DEVOLUCION -> "Devolución";
        };
    }

    public int getDiferenciaStock() {
        return stockNuevo - stockAnterior;
    }

    public String getFechaFormateada() {
        return fecha != null ? fecha.format(FORMATO_FECHA) : "N/A";
    }

    // === Getters y Setters ===

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProductoId() { return productoId; }
    public void setProductoId(int productoId) { this.productoId = productoId; }

    public String getProductoNombre() { return productoNombre; }
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }

    public String getProductoCodigo() { return productoCodigo; }
    public void setProductoCodigo(String productoCodigo) { this.productoCodigo = productoCodigo; }

    public TipoMovimiento getTipo() { return tipo; }
    public void setTipo(TipoMovimiento tipo) { this.tipo = tipo; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public int getStockAnterior() { return stockAnterior; }
    public void setStockAnterior(int stockAnterior) { this.stockAnterior = stockAnterior; }

    public int getStockNuevo() { return stockNuevo; }
    public void setStockNuevo(int stockNuevo) { this.stockNuevo = stockNuevo; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    @Override
    public String toString() {
        return String.format("| %-5d | %-10s | %-10s | %8d | %6d -> %-6d | %-16s | %-15s |",
                id, productoCodigo != null ? productoCodigo : "N/A",
                tipo, cantidad, stockAnterior, stockNuevo,
                getFechaFormateada(), usuario);
    }
}
