package com.carloscartagena.inventario.ui;

import com.carloscartagena.inventario.dao.ProductoDAO;
import com.carloscartagena.inventario.dao.ProveedorDAO;
import com.carloscartagena.inventario.dao.MovimientoDAO;
import com.carloscartagena.inventario.model.*;
import com.carloscartagena.inventario.model.MovimientoInventario.TipoMovimiento;
import com.carloscartagena.inventario.service.InventarioService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Menú principal de la aplicación (interfaz de consola).
 * Gestión completa de Productos, Proveedores, Movimientos y Reportes.
 *
 * @author Carlos Cartagena
 */
public class MenuPrincipal {

    private final Scanner scanner;
    private final ProductoDAO productoDAO;
    private final ProveedorDAO proveedorDAO;
    private final MovimientoDAO movimientoDAO;
    private final InventarioService inventarioService;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String LINEA = "═".repeat(70);
    private static final String LINEA_SIMPLE = "─".repeat(70);

    public MenuPrincipal() {
        this.scanner = new Scanner(System.in);
        this.productoDAO = new ProductoDAO();
        this.proveedorDAO = new ProveedorDAO();
        this.movimientoDAO = new MovimientoDAO();
        this.inventarioService = new InventarioService();
    }

    /**
     * Inicia el menú principal.
     */
    public void iniciar() {
        int opcion;
        do {
            mostrarMenuPrincipal();
            opcion = leerEntero("Seleccione una opción: ");
            procesarOpcionPrincipal(opcion);
        } while (opcion != 0);

        System.out.println("\n  ¡Hasta luego! Sistema cerrado correctamente.");
        System.out.println(LINEA);
    }

    private void mostrarMenuPrincipal() {
        System.out.println("\n" + LINEA);
        System.out.println("         SISTEMA DE INVENTARIO - MENÚ PRINCIPAL");
        System.out.println(LINEA);
        System.out.println("  1. Productos (CRUD)");
        System.out.println("  2. Proveedores (CRUD)");
        System.out.println("  3. Movimientos (Entrada/Salida/Ajuste/Historial)");
        System.out.println("  4. Reportes");
        System.out.println("  0. Salir");
        System.out.println(LINEA_SIMPLE);
    }

    private void procesarOpcionPrincipal(int opcion) {
        switch (opcion) {
            case 1 -> menuProductos();
            case 2 -> menuProveedores();
            case 3 -> menuMovimientos();
            case 4 -> menuReportes();
            case 0 -> {} // Salir
            default -> System.out.println("  ⚠ Opción no válida. Intente de nuevo.");
        }
    }

    // ═══════════════════════════════════════════════════════════
    // MENÚ PRODUCTOS
    // ═══════════════════════════════════════════════════════════

    private void menuProductos() {
        int opcion;
        do {
            System.out.println("\n" + LINEA);
            System.out.println("         GESTIÓN DE PRODUCTOS");
            System.out.println(LINEA);
            System.out.println("  1. Listar todos los productos");
            System.out.println("  2. Buscar producto");
            System.out.println("  3. Crear nuevo producto");
            System.out.println("  4. Actualizar producto");
            System.out.println("  5. Eliminar producto");
            System.out.println("  6. Ver detalle de producto");
            System.out.println("  0. Volver al menú principal");
            System.out.println(LINEA_SIMPLE);
            opcion = leerEntero("Seleccione: ");

            switch (opcion) {
                case 1 -> listarProductos();
                case 2 -> buscarProducto();
                case 3 -> crearProducto();
                case 4 -> actualizarProducto();
                case 5 -> eliminarProducto();
                case 6 -> verDetalleProducto();
                case 0 -> {}
                default -> System.out.println("  ⚠ Opción no válida.");
            }
        } while (opcion != 0);
    }

    private void listarProductos() {
        try {
            List<Producto> productos = productoDAO.findAll();
            System.out.println("\n  LISTADO DE PRODUCTOS (" + productos.size() + " registros)");
            System.out.println(LINEA_SIMPLE);
            System.out.printf("  %-10s | %-30s | %10s | %10s | %6s | %-8s | %-10s%n",
                    "CÓDIGO", "NOMBRE", "P.COMPRA", "P.VENTA", "STOCK", "UNIDAD", "UBICACIÓN");
            System.out.println(LINEA_SIMPLE);
            for (Producto p : productos) {
                System.out.println("  " + p);
            }
            System.out.println(LINEA_SIMPLE);
        } catch (SQLException e) {
            System.out.println("  ✖ Error al listar productos: " + e.getMessage());
        }
    }

    private void buscarProducto() {
        String termino = leerTexto("  Buscar (código o nombre): ");
        try {
            List<Producto> productos = productoDAO.buscar(termino);
            if (productos.isEmpty()) {
                System.out.println("  No se encontraron resultados para: " + termino);
            } else {
                System.out.println("\n  Resultados (" + productos.size() + "):");
                System.out.println(LINEA_SIMPLE);
                for (Producto p : productos) {
                    System.out.println("  " + p);
                }
            }
        } catch (SQLException e) {
            System.out.println("  ✖ Error en búsqueda: " + e.getMessage());
        }
    }

    private void crearProducto() {
        System.out.println("\n  NUEVO PRODUCTO");
        System.out.println(LINEA_SIMPLE);

        Producto producto = new Producto();
        producto.setCodigo(leerTexto("  Código: "));
        producto.setNombre(leerTexto("  Nombre: "));
        producto.setDescripcion(leerTexto("  Descripción: "));
        producto.setCategoriaId(leerEntero("  ID Categoría (1-8): "));
        producto.setProveedorId(leerEntero("  ID Proveedor (1-5): "));
        producto.setPrecioCompra(new BigDecimal(leerTexto("  Precio compra (Bs): ")));
        producto.setPrecioVenta(new BigDecimal(leerTexto("  Precio venta (Bs): ")));
        producto.setStockActual(leerEntero("  Stock inicial: "));
        producto.setStockMinimo(leerEntero("  Stock mínimo: "));
        producto.setStockMaximo(leerEntero("  Stock máximo: "));
        producto.setUbicacionAlmacen(leerTexto("  Ubicación almacén (ej: A1-EST01): "));
        producto.setUnidadMedida(leerTexto("  Unidad de medida (UNIDAD/CAJA/BOLSA/etc): "));

        try {
            productoDAO.crear(producto);
            System.out.println("  ✔ Producto creado exitosamente. ID: " + producto.getId());
        } catch (SQLException e) {
            System.out.println("  ✖ Error al crear producto: " + e.getMessage());
        }
    }

    private void actualizarProducto() {
        int id = leerEntero("  ID del producto a actualizar: ");
        try {
            Optional<Producto> opt = productoDAO.findById(id);
            if (opt.isEmpty()) {
                System.out.println("  ✖ Producto no encontrado.");
                return;
            }
            Producto producto = opt.get();
            System.out.println("  Producto actual: " + producto.getNombre());
            System.out.println("  (Presione Enter para mantener el valor actual)");

            String nombre = leerTextoOpcional("  Nombre [" + producto.getNombre() + "]: ");
            if (!nombre.isEmpty()) producto.setNombre(nombre);

            String desc = leerTextoOpcional("  Descripción [" + producto.getDescripcion() + "]: ");
            if (!desc.isEmpty()) producto.setDescripcion(desc);

            String precioCompra = leerTextoOpcional("  Precio compra [" + producto.getPrecioCompra() + "]: ");
            if (!precioCompra.isEmpty()) producto.setPrecioCompra(new BigDecimal(precioCompra));

            String precioVenta = leerTextoOpcional("  Precio venta [" + producto.getPrecioVenta() + "]: ");
            if (!precioVenta.isEmpty()) producto.setPrecioVenta(new BigDecimal(precioVenta));

            String ubicacion = leerTextoOpcional("  Ubicación [" + producto.getUbicacionAlmacen() + "]: ");
            if (!ubicacion.isEmpty()) producto.setUbicacionAlmacen(ubicacion);

            String unidad = leerTextoOpcional("  Unidad medida [" + producto.getUnidadMedida() + "]: ");
            if (!unidad.isEmpty()) producto.setUnidadMedida(unidad);

            productoDAO.actualizar(producto);
            System.out.println("  ✔ Producto actualizado exitosamente.");
        } catch (SQLException e) {
            System.out.println("  ✖ Error al actualizar: " + e.getMessage());
        }
    }

    private void eliminarProducto() {
        int id = leerEntero("  ID del producto a eliminar: ");
        String confirma = leerTexto("  ¿Está seguro? (S/N): ");
        if (confirma.equalsIgnoreCase("S")) {
            try {
                if (productoDAO.eliminar(id)) {
                    System.out.println("  ✔ Producto eliminado.");
                } else {
                    System.out.println("  ✖ Producto no encontrado.");
                }
            } catch (SQLException e) {
                System.out.println("  ✖ Error al eliminar: " + e.getMessage());
            }
        }
    }

    private void verDetalleProducto() {
        String codigo = leerTexto("  Código del producto: ");
        try {
            Optional<Producto> opt = productoDAO.findByCodigo(codigo);
            if (opt.isEmpty()) {
                System.out.println("  ✖ Producto no encontrado.");
                return;
            }
            Producto p = opt.get();
            System.out.println("\n" + LINEA_SIMPLE);
            System.out.println("  DETALLE DEL PRODUCTO");
            System.out.println(LINEA_SIMPLE);
            System.out.println("  ID:              " + p.getId());
            System.out.println("  Código:          " + p.getCodigo());
            System.out.println("  Nombre:          " + p.getNombre());
            System.out.println("  Descripción:     " + p.getDescripcion());
            System.out.println("  Categoría:       " + p.getCategoriaNombre());
            System.out.println("  Proveedor:       " + p.getProveedorNombre());
            System.out.println("  Precio Compra:   Bs " + p.getPrecioCompra());
            System.out.println("  Precio Venta:    Bs " + p.getPrecioVenta());
            System.out.println("  Margen:          " + p.getMargenGanancia() + "%");
            System.out.println("  Stock Actual:    " + p.getStockActual() + " " + p.getUnidadMedida());
            System.out.println("  Stock Mínimo:    " + p.getStockMinimo());
            System.out.println("  Stock Máximo:    " + p.getStockMaximo());
            System.out.println("  Ubicación:       " + p.getUbicacionAlmacen());
            System.out.println("  Valor Inventario: Bs " + p.getValorInventario());
            System.out.println("  Estado:          " + (p.isStockBajo() ? "⚠ STOCK BAJO" : p.isSobreStock() ? "⚠ SOBRE-STOCK" : "✔ Normal"));
            System.out.println(LINEA_SIMPLE);
        } catch (SQLException e) {
            System.out.println("  ✖ Error: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════════════════════════════
    // MENÚ PROVEEDORES
    // ═══════════════════════════════════════════════════════════

    private void menuProveedores() {
        int opcion;
        do {
            System.out.println("\n" + LINEA);
            System.out.println("         GESTIÓN DE PROVEEDORES");
            System.out.println(LINEA);
            System.out.println("  1. Listar todos los proveedores");
            System.out.println("  2. Buscar proveedor");
            System.out.println("  3. Crear nuevo proveedor");
            System.out.println("  4. Actualizar proveedor");
            System.out.println("  5. Eliminar proveedor");
            System.out.println("  6. Ver productos de un proveedor");
            System.out.println("  0. Volver al menú principal");
            System.out.println(LINEA_SIMPLE);
            opcion = leerEntero("Seleccione: ");

            switch (opcion) {
                case 1 -> listarProveedores();
                case 2 -> buscarProveedor();
                case 3 -> crearProveedor();
                case 4 -> actualizarProveedor();
                case 5 -> eliminarProveedor();
                case 6 -> verProductosProveedor();
                case 0 -> {}
                default -> System.out.println("  ⚠ Opción no válida.");
            }
        } while (opcion != 0);
    }

    private void listarProveedores() {
        try {
            List<Proveedor> proveedores = proveedorDAO.findAll();
            System.out.println("\n  LISTADO DE PROVEEDORES (" + proveedores.size() + " registros)");
            System.out.println(LINEA_SIMPLE);
            System.out.printf("  %-4s | %-30s | %-12s | %-20s | %-15s | %-30s%n",
                    "ID", "NOMBRE", "NIT", "CONTACTO", "TELÉFONO", "EMAIL");
            System.out.println(LINEA_SIMPLE);
            for (Proveedor p : proveedores) {
                System.out.println("  " + p);
            }
            System.out.println(LINEA_SIMPLE);
        } catch (SQLException e) {
            System.out.println("  ✖ Error al listar proveedores: " + e.getMessage());
        }
    }

    private void buscarProveedor() {
        String termino = leerTexto("  Buscar (nombre, NIT o contacto): ");
        try {
            List<Proveedor> proveedores = proveedorDAO.buscar(termino);
            if (proveedores.isEmpty()) {
                System.out.println("  No se encontraron resultados.");
            } else {
                for (Proveedor p : proveedores) {
                    System.out.println("  " + p);
                }
            }
        } catch (SQLException e) {
            System.out.println("  ✖ Error: " + e.getMessage());
        }
    }

    private void crearProveedor() {
        System.out.println("\n  NUEVO PROVEEDOR");
        System.out.println(LINEA_SIMPLE);

        Proveedor proveedor = new Proveedor();
        proveedor.setNombre(leerTexto("  Nombre empresa: "));
        proveedor.setNit(leerTexto("  NIT: "));
        proveedor.setContacto(leerTexto("  Persona de contacto: "));
        proveedor.setTelefono(leerTexto("  Teléfono: "));
        proveedor.setEmail(leerTexto("  Email: "));
        proveedor.setDireccion(leerTexto("  Dirección: "));
        proveedor.setCiudad(leerTexto("  Ciudad: "));

        try {
            proveedorDAO.crear(proveedor);
            System.out.println("  ✔ Proveedor creado exitosamente. ID: " + proveedor.getId());
        } catch (SQLException e) {
            System.out.println("  ✖ Error al crear proveedor: " + e.getMessage());
        }
    }

    private void actualizarProveedor() {
        int id = leerEntero("  ID del proveedor a actualizar: ");
        try {
            Optional<Proveedor> opt = proveedorDAO.findById(id);
            if (opt.isEmpty()) {
                System.out.println("  ✖ Proveedor no encontrado.");
                return;
            }
            Proveedor proveedor = opt.get();
            System.out.println("  Proveedor actual: " + proveedor.getNombre());
            System.out.println("  (Presione Enter para mantener el valor actual)");

            String nombre = leerTextoOpcional("  Nombre [" + proveedor.getNombre() + "]: ");
            if (!nombre.isEmpty()) proveedor.setNombre(nombre);

            String contacto = leerTextoOpcional("  Contacto [" + proveedor.getContacto() + "]: ");
            if (!contacto.isEmpty()) proveedor.setContacto(contacto);

            String telefono = leerTextoOpcional("  Teléfono [" + proveedor.getTelefono() + "]: ");
            if (!telefono.isEmpty()) proveedor.setTelefono(telefono);

            String email = leerTextoOpcional("  Email [" + proveedor.getEmail() + "]: ");
            if (!email.isEmpty()) proveedor.setEmail(email);

            String direccion = leerTextoOpcional("  Dirección [" + proveedor.getDireccion() + "]: ");
            if (!direccion.isEmpty()) proveedor.setDireccion(direccion);

            proveedorDAO.actualizar(proveedor);
            System.out.println("  ✔ Proveedor actualizado exitosamente.");
        } catch (SQLException e) {
            System.out.println("  ✖ Error al actualizar: " + e.getMessage());
        }
    }

    private void eliminarProveedor() {
        int id = leerEntero("  ID del proveedor a eliminar: ");
        String confirma = leerTexto("  ¿Está seguro? (S/N): ");
        if (confirma.equalsIgnoreCase("S")) {
            try {
                if (proveedorDAO.eliminar(id)) {
                    System.out.println("  ✔ Proveedor eliminado.");
                } else {
                    System.out.println("  ✖ Proveedor no encontrado.");
                }
            } catch (SQLException e) {
                System.out.println("  ✖ Error al eliminar: " + e.getMessage());
            }
        }
    }

    private void verProductosProveedor() {
        int id = leerEntero("  ID del proveedor: ");
        try {
            Optional<Proveedor> opt = proveedorDAO.findById(id);
            if (opt.isEmpty()) {
                System.out.println("  ✖ Proveedor no encontrado.");
                return;
            }
            List<Producto> productos = productoDAO.findByProveedor(id);
            System.out.println("\n  Productos de: " + opt.get().getNombre());
            System.out.println(LINEA_SIMPLE);
            if (productos.isEmpty()) {
                System.out.println("  No tiene productos registrados.");
            } else {
                for (Producto p : productos) {
                    System.out.println("  " + p);
                }
            }
        } catch (SQLException e) {
            System.out.println("  ✖ Error: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════════════════════════════
    // MENÚ MOVIMIENTOS
    // ═══════════════════════════════════════════════════════════

    private void menuMovimientos() {
        int opcion;
        do {
            System.out.println("\n" + LINEA);
            System.out.println("         MOVIMIENTOS DE INVENTARIO");
            System.out.println(LINEA);
            System.out.println("  1. Registrar Entrada (Compra)");
            System.out.println("  2. Registrar Salida (Venta/Despacho)");
            System.out.println("  3. Ajuste de Inventario");
            System.out.println("  4. Registrar Devolución");
            System.out.println("  5. Historial de movimientos");
            System.out.println("  6. Movimientos por producto");
            System.out.println("  0. Volver al menú principal");
            System.out.println(LINEA_SIMPLE);
            opcion = leerEntero("Seleccione: ");

            switch (opcion) {
                case 1 -> registrarEntrada();
                case 2 -> registrarSalida();
                case 3 -> registrarAjuste();
                case 4 -> registrarDevolucion();
                case 5 -> verHistorial();
                case 6 -> movimientosPorProducto();
                case 0 -> {}
                default -> System.out.println("  ⚠ Opción no válida.");
            }
        } while (opcion != 0);
    }

    private void registrarEntrada() {
        System.out.println("\n  ENTRADA DE MERCADERÍA");
        System.out.println(LINEA_SIMPLE);

        int productoId = leerEntero("  ID del producto: ");
        int cantidad = leerEntero("  Cantidad: ");
        String motivo = leerTexto("  Motivo: ");
        String referencia = leerTexto("  Referencia (OC): ");
        String usuario = leerTexto("  Usuario: ");

        try {
            MovimientoInventario mov = inventarioService.registrarEntrada(
                    productoId, cantidad, motivo, referencia, usuario);
            System.out.println("  ✔ Entrada registrada exitosamente.");
            System.out.printf("  Stock: %d → %d%n", mov.getStockAnterior(), mov.getStockNuevo());
        } catch (Exception e) {
            System.out.println("  ✖ Error: " + e.getMessage());
        }
    }

    private void registrarSalida() {
        System.out.println("\n  SALIDA DE MERCADERÍA");
        System.out.println(LINEA_SIMPLE);

        int productoId = leerEntero("  ID del producto: ");
        int cantidad = leerEntero("  Cantidad: ");
        String motivo = leerTexto("  Motivo: ");
        String referencia = leerTexto("  Referencia (Factura): ");
        String usuario = leerTexto("  Usuario: ");

        try {
            MovimientoInventario mov = inventarioService.registrarSalida(
                    productoId, cantidad, motivo, referencia, usuario);
            System.out.println("  ✔ Salida registrada exitosamente.");
            System.out.printf("  Stock: %d → %d%n", mov.getStockAnterior(), mov.getStockNuevo());
        } catch (Exception e) {
            System.out.println("  ✖ Error: " + e.getMessage());
        }
    }

    private void registrarAjuste() {
        System.out.println("\n  AJUSTE DE INVENTARIO");
        System.out.println(LINEA_SIMPLE);

        int productoId = leerEntero("  ID del producto: ");
        int cantidad = leerEntero("  Cantidad (positiva=suma, negativa=resta): ");
        String motivo = leerTexto("  Motivo del ajuste: ");
        String usuario = leerTexto("  Usuario: ");

        try {
            MovimientoInventario mov = inventarioService.ajustarInventario(
                    productoId, cantidad, motivo, usuario);
            System.out.println("  ✔ Ajuste registrado exitosamente.");
            System.out.printf("  Stock: %d → %d%n", mov.getStockAnterior(), mov.getStockNuevo());
        } catch (Exception e) {
            System.out.println("  ✖ Error: " + e.getMessage());
        }
    }

    private void registrarDevolucion() {
        System.out.println("\n  DEVOLUCIÓN DE MERCADERÍA");
        System.out.println(LINEA_SIMPLE);

        int productoId = leerEntero("  ID del producto: ");
        int cantidad = leerEntero("  Cantidad devuelta: ");
        String motivo = leerTexto("  Motivo de devolución: ");
        String referencia = leerTexto("  Referencia: ");
        String usuario = leerTexto("  Usuario: ");

        try {
            MovimientoInventario mov = inventarioService.registrarDevolucion(
                    productoId, cantidad, motivo, referencia, usuario);
            System.out.println("  ✔ Devolución registrada exitosamente.");
            System.out.printf("  Stock: %d → %d%n", mov.getStockAnterior(), mov.getStockNuevo());
        } catch (Exception e) {
            System.out.println("  ✖ Error: " + e.getMessage());
        }
    }

    private void verHistorial() {
        try {
            List<MovimientoInventario> movimientos = movimientoDAO.findAll();
            System.out.println("\n  HISTORIAL DE MOVIMIENTOS (Últimos 50)");
            System.out.println(LINEA_SIMPLE);
            System.out.printf("  %-5s | %-10s | %-10s | %8s | %15s | %-16s | %-15s%n",
                    "ID", "CÓDIGO", "TIPO", "CANT.", "STOCK", "FECHA", "USUARIO");
            System.out.println(LINEA_SIMPLE);
            for (MovimientoInventario m : movimientos) {
                System.out.println("  " + m);
            }
            System.out.println(LINEA_SIMPLE);
        } catch (SQLException e) {
            System.out.println("  ✖ Error: " + e.getMessage());
        }
    }

    private void movimientosPorProducto() {
        int id = leerEntero("  ID del producto: ");
        try {
            List<MovimientoInventario> movimientos = movimientoDAO.findByProducto(id);
            if (movimientos.isEmpty()) {
                System.out.println("  No hay movimientos para este producto.");
            } else {
                System.out.println("\n  Movimientos del producto (total: " + movimientos.size() + ")");
                System.out.println(LINEA_SIMPLE);
                for (MovimientoInventario m : movimientos) {
                    System.out.println("  " + m);
                }
            }
        } catch (SQLException e) {
            System.out.println("  ✖ Error: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════════════════════════════
    // MENÚ REPORTES
    // ═══════════════════════════════════════════════════════════

    private void menuReportes() {
        int opcion;
        do {
            System.out.println("\n" + LINEA);
            System.out.println("         REPORTES DEL INVENTARIO");
            System.out.println(LINEA);
            System.out.println("  1. Valor total del inventario");
            System.out.println("  2. Movimientos por rango de fechas");
            System.out.println("  3. Productos con stock bajo");
            System.out.println("  4. Alertas activas");
            System.out.println("  5. Productos con sobre-stock");
            System.out.println("  0. Volver al menú principal");
            System.out.println(LINEA_SIMPLE);
            opcion = leerEntero("Seleccione: ");

            switch (opcion) {
                case 1 -> reporteValorInventario();
                case 2 -> reporteMovimientosFechas();
                case 3 -> reporteStockBajo();
                case 4 -> reporteAlertas();
                case 5 -> reporteSobreStock();
                case 0 -> {}
                default -> System.out.println("  ⚠ Opción no válida.");
            }
        } while (opcion != 0);
    }

    private void reporteValorInventario() {
        try {
            BigDecimal valor = inventarioService.getValorTotalInventario();
            System.out.println("\n" + LINEA_SIMPLE);
            System.out.println("  VALOR TOTAL DEL INVENTARIO");
            System.out.println(LINEA_SIMPLE);
            System.out.printf("  Valor Total: Bs %,.2f%n", valor);
            System.out.println(LINEA_SIMPLE);
        } catch (SQLException e) {
            System.out.println("  ✖ Error: " + e.getMessage());
        }
    }

    private void reporteMovimientosFechas() {
        System.out.println("  Ingrese el rango de fechas (formato: dd/MM/yyyy)");
        String inicioStr = leerTexto("  Fecha inicio: ");
        String finStr = leerTexto("  Fecha fin: ");

        try {
            LocalDate inicio = LocalDate.parse(inicioStr, DATE_FORMAT);
            LocalDate fin = LocalDate.parse(finStr, DATE_FORMAT);

            List<MovimientoInventario> movimientos = inventarioService.getMovimientosPorFechas(inicio, fin);
            System.out.println("\n  MOVIMIENTOS DEL " + inicioStr + " AL " + finStr);
            System.out.println("  Total: " + movimientos.size() + " movimientos");
            System.out.println(LINEA_SIMPLE);
            for (MovimientoInventario m : movimientos) {
                System.out.println("  " + m);
            }
            System.out.println(LINEA_SIMPLE);
        } catch (DateTimeParseException e) {
            System.out.println("  ✖ Formato de fecha inválido. Use dd/MM/yyyy");
        } catch (SQLException e) {
            System.out.println("  ✖ Error: " + e.getMessage());
        }
    }

    private void reporteStockBajo() {
        try {
            List<Producto> productos = inventarioService.getProductosStockBajo();
            System.out.println("\n  PRODUCTOS CON STOCK BAJO (" + productos.size() + ")");
            System.out.println(LINEA_SIMPLE);
            if (productos.isEmpty()) {
                System.out.println("  ✔ No hay productos con stock bajo.");
            } else {
                System.out.printf("  %-10s | %-30s | %6s | %6s | %-10s%n",
                        "CÓDIGO", "NOMBRE", "ACTUAL", "MÍNIMO", "UBICACIÓN");
                System.out.println(LINEA_SIMPLE);
                for (Producto p : productos) {
                    System.out.printf("  %-10s | %-30s | %6d | %6d | %-10s%n",
                            p.getCodigo(), p.getNombre(), p.getStockActual(),
                            p.getStockMinimo(), p.getUbicacionAlmacen());
                }
            }
            System.out.println(LINEA_SIMPLE);
        } catch (SQLException e) {
            System.out.println("  ✖ Error: " + e.getMessage());
        }
    }

    private void reporteAlertas() {
        try {
            List<AlertaStock> alertas = inventarioService.verificarAlertas();
            System.out.println("\n  ALERTAS ACTIVAS (" + alertas.size() + ")");
            System.out.println(LINEA_SIMPLE);
            if (alertas.isEmpty()) {
                System.out.println("  ✔ No hay alertas activas. Todo está en orden.");
            } else {
                for (AlertaStock alerta : alertas) {
                    System.out.println(alerta);
                }
            }
            System.out.println(LINEA_SIMPLE);
        } catch (SQLException e) {
            System.out.println("  ✖ Error: " + e.getMessage());
        }
    }

    private void reporteSobreStock() {
        try {
            List<Producto> productos = inventarioService.getProductosSobreStock();
            System.out.println("\n  PRODUCTOS CON SOBRE-STOCK (" + productos.size() + ")");
            System.out.println(LINEA_SIMPLE);
            if (productos.isEmpty()) {
                System.out.println("  ✔ No hay productos con sobre-stock.");
            } else {
                System.out.printf("  %-10s | %-30s | %6s | %6s | %-10s%n",
                        "CÓDIGO", "NOMBRE", "ACTUAL", "MÁXIMO", "UBICACIÓN");
                System.out.println(LINEA_SIMPLE);
                for (Producto p : productos) {
                    System.out.printf("  %-10s | %-30s | %6d | %6d | %-10s%n",
                            p.getCodigo(), p.getNombre(), p.getStockActual(),
                            p.getStockMaximo(), p.getUbicacionAlmacen());
                }
            }
            System.out.println(LINEA_SIMPLE);
        } catch (SQLException e) {
            System.out.println("  ✖ Error: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════════════════════════════
    // UTILIDADES DE ENTRADA
    // ═══════════════════════════════════════════════════════════

    private String leerTexto(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private String leerTextoOpcional(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int leerEntero(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Ingrese un número válido.");
            }
        }
    }
}
