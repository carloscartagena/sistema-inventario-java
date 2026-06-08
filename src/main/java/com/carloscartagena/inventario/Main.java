package com.carloscartagena.inventario;

import com.carloscartagena.inventario.config.DatabaseConfig;
import com.carloscartagena.inventario.model.AlertaStock;
import com.carloscartagena.inventario.service.InventarioService;
import com.carloscartagena.inventario.ui.MenuPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Clase principal del Sistema de Inventario.
 * Punto de entrada de la aplicación.
 *
 * @author Carlos Cartagena
 */
public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        mostrarBanner();

        // Verificar conexión a base de datos
        if (!verificarConexion()) {
            System.out.println("\n  ✖ No se pudo conectar a la base de datos.");
            System.out.println("  Verifique la configuración en: src/main/resources/database.properties");
            System.out.println("  Asegúrese de que MySQL esté en ejecución y la base de datos exista.");
            System.out.println("\n  Para crear la base de datos, ejecute: src/main/resources/schema.sql");
            System.exit(1);
        }

        System.out.println("  ✔ Conexión a base de datos establecida correctamente\n");

        // Verificar alertas al iniciar
        verificarAlertasInicio();

        // Iniciar menú principal
        MenuPrincipal menu = new MenuPrincipal();
        menu.iniciar();

        // Cerrar pool de conexiones al salir
        DatabaseConfig.getInstance().cerrarPool();
        logger.info("Sistema de Inventario finalizado correctamente");
    }

    /**
     * Muestra el banner de la aplicación.
     */
    private static void mostrarBanner() {
        String banner = """
                
            ╔══════════════════════════════════════════════════════════════════╗
            ║                                                                  ║
            ║    ███████╗██╗███╗   ██╗██╗   ██╗███████╗███╗   ██╗████████╗   ║
            ║    ██╔════╝██║████╗  ██║██║   ██║██╔════╝████╗  ██║╚══██╔══╝   ║
            ║    ███████╗██║██╔██╗ ██║██║   ██║█████╗  ██╔██╗ ██║   ██║      ║
            ║    ╚════██║██║██║╚██╗██║╚██╗ ██╔╝██╔══╝  ██║╚██╗██║   ██║      ║
            ║    ███████║██║██║ ╚████║ ╚████╔╝ ███████╗██║ ╚████║   ██║      ║
            ║    ╚══════╝╚═╝╚═╝  ╚═══╝  ╚═══╝  ╚══════╝╚═╝  ╚═══╝   ╚═╝      ║
            ║                                                                  ║
            ║          SISTEMA DE INVENTARIO Y ALMACÉN v1.0.0                  ║
            ║          Desarrollado por: Carlos Cartagena                       ║
            ║          Java 17 | JDBC | MySQL | HikariCP                       ║
            ║                                                                  ║
            ╚══════════════════════════════════════════════════════════════════╝
            """;
        System.out.println(banner);
    }

    /**
     * Verifica la conexión a la base de datos.
     */
    private static boolean verificarConexion() {
        System.out.println("  Conectando a la base de datos...");
        try {
            DatabaseConfig dbConfig = DatabaseConfig.getInstance();
            return dbConfig.testConnection();
        } catch (Exception e) {
            logger.error("Error de conexión: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Verifica y muestra alertas de stock al iniciar el sistema.
     */
    private static void verificarAlertasInicio() {
        try {
            InventarioService service = new InventarioService();
            List<AlertaStock> alertas = service.verificarAlertas();

            if (!alertas.isEmpty()) {
                System.out.println("  ╔══════════════════════════════════════════════════════════╗");
                System.out.println("  ║  ⚠  ALERTAS DE STOCK DETECTADAS: " +
                        String.format("%-23s", alertas.size() + " alerta(s)") + "║");
                System.out.println("  ╠══════════════════════════════════════════════════════════╣");
                for (AlertaStock alerta : alertas) {
                    System.out.println("  ║  " + alerta);
                }
                System.out.println("  ╚══════════════════════════════════════════════════════════╝");
                System.out.println();
            } else {
                System.out.println("  ✔ No hay alertas de stock. Todo está en orden.\n");
            }
        } catch (Exception e) {
            logger.warn("No se pudieron verificar alertas: {}", e.getMessage());
        }
    }
}
