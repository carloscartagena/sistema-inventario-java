package com.carloscartagena.inventario.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Configuración de conexión a base de datos usando HikariCP.
 * Implementa patrón Singleton para pool de conexiones.
 *
 * @author Carlos Cartagena
 */
public class DatabaseConfig {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseConfig.class);
    private static final String CONFIG_FILE = "database.properties";

    private static volatile DatabaseConfig instance;
    private HikariDataSource dataSource;

    private DatabaseConfig() {
        inicializarDataSource();
    }

    /**
     * Obtiene la instancia única de DatabaseConfig (Singleton thread-safe).
     */
    public static DatabaseConfig getInstance() {
        if (instance == null) {
            synchronized (DatabaseConfig.class) {
                if (instance == null) {
                    instance = new DatabaseConfig();
                }
            }
        }
        return instance;
    }

    /**
     * Inicializa el pool de conexiones HikariCP.
     */
    private void inicializarDataSource() {
        try {
            Properties props = cargarPropiedades();

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(props.getProperty("db.url"));
            config.setUsername(props.getProperty("db.username"));
            config.setPassword(props.getProperty("db.password"));
            config.setDriverClassName(props.getProperty("db.driver"));

            // Configuración del pool
            config.setPoolName(props.getProperty("hikari.poolName", "InventarioPool"));
            config.setMaximumPoolSize(Integer.parseInt(props.getProperty("hikari.maximumPoolSize", "10")));
            config.setMinimumIdle(Integer.parseInt(props.getProperty("hikari.minimumIdle", "5")));
            config.setConnectionTimeout(Long.parseLong(props.getProperty("hikari.connectionTimeout", "30000")));
            config.setIdleTimeout(Long.parseLong(props.getProperty("hikari.idleTimeout", "600000")));
            config.setMaxLifetime(Long.parseLong(props.getProperty("hikari.maxLifetime", "1800000")));

            // Optimizaciones
            config.addDataSourceProperty("cachePrepStmts", props.getProperty("hikari.cachePrepStmts", "true"));
            config.addDataSourceProperty("prepStmtCacheSize", props.getProperty("hikari.prepStmtCacheSize", "250"));
            config.addDataSourceProperty("prepStmtCacheSqlLimit", props.getProperty("hikari.prepStmtCacheSqlLimit", "2048"));

            dataSource = new HikariDataSource(config);
            logger.info("Pool de conexiones HikariCP inicializado correctamente");
            logger.info("Pool: {} | Max conexiones: {} | Min idle: {}",
                    config.getPoolName(), config.getMaximumPoolSize(), config.getMinimumIdle());

        } catch (Exception e) {
            logger.error("Error al inicializar el pool de conexiones: {}", e.getMessage());
            throw new RuntimeException("No se pudo inicializar la conexión a la base de datos", e);
        }
    }

    /**
     * Carga las propiedades de configuración desde el archivo.
     */
    private Properties cargarPropiedades() throws IOException {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new IOException("No se encontró el archivo de configuración: " + CONFIG_FILE);
            }
            props.load(input);
        }
        return props;
    }

    /**
     * Obtiene una conexión del pool.
     */
    public Connection getConnection() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            throw new SQLException("El pool de conexiones no está disponible");
        }
        return dataSource.getConnection();
    }

    /**
     * Prueba la conexión a la base de datos.
     */
    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            boolean isValid = conn.isValid(5);
            if (isValid) {
                logger.info("Conexión a base de datos verificada exitosamente");
                logger.info("Base de datos: {} | URL: {}",
                        conn.getCatalog(), conn.getMetaData().getURL());
            }
            return isValid;
        } catch (SQLException e) {
            logger.error("Error al verificar conexión: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Cierra el pool de conexiones.
     */
    public void cerrarPool() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("Pool de conexiones cerrado correctamente");
        }
    }

    /**
     * Obtiene el DataSource para uso directo.
     */
    public HikariDataSource getDataSource() {
        return dataSource;
    }
}
