package com.carloscartagena.inventario.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Modelo que representa una alerta de stock (bajo o sobre-stock).
 *
 * @author Carlos Cartagena
 */
public class AlertaStock {

    public enum TipoAlerta {
        STOCK_BAJO, SOBRE_STOCK, SIN_STOCK
    }

    private int productoId;
    private String productoCodigo;
    private String productoNombre;
    private String ubicacionAlmacen;
    private int stockActual;
    private int stockMinimo;
    private int stockMaximo;
    private TipoAlerta tipo;
    private String mensaje;
    private LocalDateTime fechaDeteccion;

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public AlertaStock() {
        this.fechaDeteccion = LocalDateTime.now();
    }

    public AlertaStock(Producto producto, TipoAlerta tipo) {
        this();
        this.productoId = producto.getId();
        this.productoCodigo = producto.getCodigo();
        this.productoNombre = producto.getNombre();
        this.ubicacionAlmacen = producto.getUbicacionAlmacen();
        this.stockActual = producto.getStockActual();
        this.stockMinimo = producto.getStockMinimo();
        this.stockMaximo = producto.getStockMaximo();
        this.tipo = tipo;
        this.mensaje = generarMensaje();
    }

    private String generarMensaje() {
        return switch (tipo) {
            case SIN_STOCK -> String.format("SIN STOCK - %s (%s). Ubicación: %s",
                    productoNombre, productoCodigo, ubicacionAlmacen);
            case STOCK_BAJO -> String.format("STOCK BAJO - %s (%s). Actual: %d, Mínimo: %d. Ubicación: %s",
                    productoNombre, productoCodigo, stockActual, stockMinimo, ubicacionAlmacen);
            case SOBRE_STOCK -> String.format("SOBRE-STOCK - %s (%s). Actual: %d, Máximo: %d. Ubicación: %s",
                    productoNombre, productoCodigo, stockActual, stockMaximo, ubicacionAlmacen);
        };
    }

    public String getNivelUrgencia() {
        return switch (tipo) {
            case SIN_STOCK -> "CRITICO";
            case STOCK_BAJO -> "ALTO";
            case SOBRE_STOCK -> "MEDIO";
        };
    }

    // === Getters y Setters ===

    public int getProductoId() { return productoId; }
    public void setProductoId(int productoId) { this.productoId = productoId; }

    public String getProductoCodigo() { return productoCodigo; }
    public void setProductoCodigo(String productoCodigo) { this.productoCodigo = productoCodigo; }

    public String getProductoNombre() { return productoNombre; }
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }

    public String getUbicacionAlmacen() { return ubicacionAlmacen; }
    public void setUbicacionAlmacen(String ubicacionAlmacen) { this.ubicacionAlmacen = ubicacionAlmacen; }

    public int getStockActual() { return stockActual; }
    public void setStockActual(int stockActual) { this.stockActual = stockActual; }

    public int getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(int stockMinimo) { this.stockMinimo = stockMinimo; }

    public int getStockMaximo() { return stockMaximo; }
    public void setStockMaximo(int stockMaximo) { this.stockMaximo = stockMaximo; }

    public TipoAlerta getTipo() { return tipo; }
    public void setTipo(TipoAlerta tipo) { this.tipo = tipo; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public LocalDateTime getFechaDeteccion() { return fechaDeteccion; }
    public void setFechaDeteccion(LocalDateTime fechaDeteccion) { this.fechaDeteccion = fechaDeteccion; }

    @Override
    public String toString() {
        return String.format("  [%s] %s | Stock: %d | %s",
                getNivelUrgencia(), productoCodigo, stockActual,
                fechaDeteccion.format(FORMATO_FECHA));
    }
}
