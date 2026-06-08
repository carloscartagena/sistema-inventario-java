package com.carloscartagena.inventario.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Modelo que representa un producto en el inventario.
 * Incluye gestión de stock, ubicación en almacén y unidad de medida.
 *
 * @author Carlos Cartagena
 */
public class Producto {

    private int id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private int categoriaId;
    private String categoriaNombre;
    private int proveedorId;
    private String proveedorNombre;
    private BigDecimal precioCompra;
    private BigDecimal precioVenta;
    private int stockActual;
    private int stockMinimo;
    private int stockMaximo;
    private String ubicacionAlmacen;
    private String unidadMedida;
    private boolean activo;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    public Producto() {
        this.activo = true;
        this.stockMinimo = 5;
        this.stockMaximo = 1000;
        this.unidadMedida = "UNIDAD";
        this.precioCompra = BigDecimal.ZERO;
        this.precioVenta = BigDecimal.ZERO;
    }

    public Producto(String codigo, String nombre, int categoriaId, int proveedorId,
                    BigDecimal precioCompra, BigDecimal precioVenta) {
        this();
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoriaId = categoriaId;
        this.proveedorId = proveedorId;
        this.precioCompra = precioCompra;
        this.precioVenta = precioVenta;
    }

    // === Métodos de gestión de stock ===

    public boolean isStockBajo() {
        return stockActual <= stockMinimo;
    }

    public boolean isSobreStock() {
        return stockActual >= stockMaximo;
    }

    public boolean puedeRetirar(int cantidad) {
        return stockActual >= cantidad;
    }

    public void agregarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser positiva");
        }
        this.stockActual += cantidad;
    }

    public void retirarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser positiva");
        }
        if (!puedeRetirar(cantidad)) {
            throw new IllegalStateException(
                    String.format("Stock insuficiente. Disponible: %d, Solicitado: %d", stockActual, cantidad));
        }
        this.stockActual -= cantidad;
    }

    public BigDecimal getValorInventario() {
        return precioCompra.multiply(BigDecimal.valueOf(stockActual));
    }

    public BigDecimal getMargenGanancia() {
        if (precioCompra.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        return precioVenta.subtract(precioCompra)
                .divide(precioCompra, 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }

    // === Getters y Setters ===

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public int getCategoriaId() { return categoriaId; }
    public void setCategoriaId(int categoriaId) { this.categoriaId = categoriaId; }

    public String getCategoriaNombre() { return categoriaNombre; }
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }

    public int getProveedorId() { return proveedorId; }
    public void setProveedorId(int proveedorId) { this.proveedorId = proveedorId; }

    public String getProveedorNombre() { return proveedorNombre; }
    public void setProveedorNombre(String proveedorNombre) { this.proveedorNombre = proveedorNombre; }

    public BigDecimal getPrecioCompra() { return precioCompra; }
    public void setPrecioCompra(BigDecimal precioCompra) { this.precioCompra = precioCompra; }

    public BigDecimal getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(BigDecimal precioVenta) { this.precioVenta = precioVenta; }

    public int getStockActual() { return stockActual; }
    public void setStockActual(int stockActual) { this.stockActual = stockActual; }

    public int getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(int stockMinimo) { this.stockMinimo = stockMinimo; }

    public int getStockMaximo() { return stockMaximo; }
    public void setStockMaximo(int stockMaximo) { this.stockMaximo = stockMaximo; }

    public String getUbicacionAlmacen() { return ubicacionAlmacen; }
    public void setUbicacionAlmacen(String ubicacionAlmacen) { this.ubicacionAlmacen = ubicacionAlmacen; }

    public String getUnidadMedida() { return unidadMedida; }
    public void setUnidadMedida(String unidadMedida) { this.unidadMedida = unidadMedida; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    @Override
    public String toString() {
        return String.format("| %-10s | %-30s | %8.2f Bs | %8.2f Bs | %6d | %-8s | %-10s |",
                codigo, nombre.length() > 30 ? nombre.substring(0, 27) + "..." : nombre,
                precioCompra, precioVenta, stockActual, unidadMedida, ubicacionAlmacen);
    }
}
