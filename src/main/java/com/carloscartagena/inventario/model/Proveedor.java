package com.carloscartagena.inventario.model;

import java.time.LocalDateTime;

/**
 * Modelo que representa un proveedor del sistema de inventario.
 *
 * @author Carlos Cartagena
 */
public class Proveedor {

    private int id;
    private String nombre;
    private String nit;
    private String contacto;
    private String telefono;
    private String email;
    private String direccion;
    private String ciudad;
    private boolean activo;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    public Proveedor() {
        this.activo = true;
        this.ciudad = "Santa Cruz";
    }

    public Proveedor(String nombre, String nit, String contacto, String telefono,
                     String email, String direccion) {
        this();
        this.nombre = nombre;
        this.nit = nit;
        this.contacto = contacto;
        this.telefono = telefono;
        this.email = email;
        this.direccion = direccion;
    }

    // === Getters y Setters ===

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getNit() { return nit; }
    public void setNit(String nit) { this.nit = nit; }

    public String getContacto() { return contacto; }
    public void setContacto(String contacto) { this.contacto = contacto; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    @Override
    public String toString() {
        return String.format("| %-4d | %-30s | %-12s | %-20s | %-15s | %-30s |",
                id, nombre.length() > 30 ? nombre.substring(0, 27) + "..." : nombre,
                nit, contacto != null ? contacto : "N/A",
                telefono != null ? telefono : "N/A",
                email != null ? email : "N/A");
    }
}
