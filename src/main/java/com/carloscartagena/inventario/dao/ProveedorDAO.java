package com.carloscartagena.inventario.dao;

import com.carloscartagena.inventario.config.DatabaseConfig;
import com.carloscartagena.inventario.model.Proveedor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object para la entidad Proveedor.
 * CRUD completo + búsqueda.
 *
 * @author Carlos Cartagena
 */
public class ProveedorDAO {

    private static final Logger logger = LoggerFactory.getLogger(ProveedorDAO.class);
    private final DatabaseConfig dbConfig;

    private static final String SQL_INSERT = """
            INSERT INTO proveedores (nombre, nit, contacto, telefono, email, direccion, ciudad)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_UPDATE = """
            UPDATE proveedores SET nombre=?, nit=?, contacto=?, telefono=?,
            email=?, direccion=?, ciudad=?, activo=?
            WHERE id=?
            """;

    private static final String SQL_FIND_BY_ID =
            "SELECT * FROM proveedores WHERE id = ?";

    private static final String SQL_FIND_ALL =
            "SELECT * FROM proveedores WHERE activo = TRUE ORDER BY nombre";

    private static final String SQL_SEARCH = """
            SELECT * FROM proveedores
            WHERE (nombre LIKE ? OR nit LIKE ? OR contacto LIKE ?) AND activo = TRUE
            ORDER BY nombre
            """;

    private static final String SQL_FIND_BY_NIT =
            "SELECT * FROM proveedores WHERE nit = ?";

    private static final String SQL_DELETE =
            "UPDATE proveedores SET activo = FALSE WHERE id = ?";

    public ProveedorDAO() {
        this.dbConfig = DatabaseConfig.getInstance();
    }

    /**
     * Crea un nuevo proveedor.
     */
    public Proveedor crear(Proveedor proveedor) throws SQLException {
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, proveedor.getNombre());
            stmt.setString(2, proveedor.getNit());
            stmt.setString(3, proveedor.getContacto());
            stmt.setString(4, proveedor.getTelefono());
            stmt.setString(5, proveedor.getEmail());
            stmt.setString(6, proveedor.getDireccion());
            stmt.setString(7, proveedor.getCiudad());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        proveedor.setId(rs.getInt(1));
                    }
                }
            }
            logger.info("Proveedor creado: {} (NIT: {})", proveedor.getNombre(), proveedor.getNit());
            return proveedor;
        }
    }

    /**
     * Actualiza un proveedor existente.
     */
    public boolean actualizar(Proveedor proveedor) throws SQLException {
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE)) {

            stmt.setString(1, proveedor.getNombre());
            stmt.setString(2, proveedor.getNit());
            stmt.setString(3, proveedor.getContacto());
            stmt.setString(4, proveedor.getTelefono());
            stmt.setString(5, proveedor.getEmail());
            stmt.setString(6, proveedor.getDireccion());
            stmt.setString(7, proveedor.getCiudad());
            stmt.setBoolean(8, proveedor.isActivo());
            stmt.setInt(9, proveedor.getId());

            boolean updated = stmt.executeUpdate() > 0;
            if (updated) {
                logger.info("Proveedor actualizado: {}", proveedor.getNombre());
            }
            return updated;
        }
    }

    /**
     * Busca un proveedor por ID.
     */
    public Optional<Proveedor> findById(int id) throws SQLException {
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
     * Busca un proveedor por NIT.
     */
    public Optional<Proveedor> findByNit(String nit) throws SQLException {
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_NIT)) {

            stmt.setString(1, nit);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Lista todos los proveedores activos.
     */
    public List<Proveedor> findAll() throws SQLException {
        List<Proveedor> proveedores = new ArrayList<>();
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                proveedores.add(mapResultSet(rs));
            }
        }
        return proveedores;
    }

    /**
     * Busca proveedores por nombre, NIT o contacto.
     */
    public List<Proveedor> buscar(String termino) throws SQLException {
        List<Proveedor> proveedores = new ArrayList<>();
        String searchTerm = "%" + termino + "%";
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_SEARCH)) {

            stmt.setString(1, searchTerm);
            stmt.setString(2, searchTerm);
            stmt.setString(3, searchTerm);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    proveedores.add(mapResultSet(rs));
                }
            }
        }
        return proveedores;
    }

    /**
     * Elimina lógicamente un proveedor.
     */
    public boolean eliminar(int id) throws SQLException {
        try (Connection conn = dbConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_DELETE)) {

            stmt.setInt(1, id);
            boolean deleted = stmt.executeUpdate() > 0;
            if (deleted) {
                logger.info("Proveedor eliminado (lógico) ID: {}", id);
            }
            return deleted;
        }
    }

    /**
     * Mapea un ResultSet a un objeto Proveedor.
     */
    private Proveedor mapResultSet(ResultSet rs) throws SQLException {
        Proveedor p = new Proveedor();
        p.setId(rs.getInt("id"));
        p.setNombre(rs.getString("nombre"));
        p.setNit(rs.getString("nit"));
        p.setContacto(rs.getString("contacto"));
        p.setTelefono(rs.getString("telefono"));
        p.setEmail(rs.getString("email"));
        p.setDireccion(rs.getString("direccion"));
        p.setCiudad(rs.getString("ciudad"));
        p.setActivo(rs.getBoolean("activo"));
        p.setFechaCreacion(rs.getTimestamp("fecha_creacion") != null ?
                rs.getTimestamp("fecha_creacion").toLocalDateTime() : null);
        p.setFechaActualizacion(rs.getTimestamp("fecha_actualizacion") != null ?
                rs.getTimestamp("fecha_actualizacion").toLocalDateTime() : null);
        return p;
    }
}
