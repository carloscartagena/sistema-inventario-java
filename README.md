# Sistema de Inventario y Almacén

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![HikariCP](https://img.shields.io/badge/HikariCP-5.1.0-green?style=for-the-badge)
![License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)

Sistema completo de gestión de inventario para almacenes desarrollado en **Java 17** con arquitectura en capas (DAO + Service + UI). Implementa conexión a **MySQL** mediante **JDBC** con pool de conexiones **HikariCP** para alto rendimiento.

---

## Características Principales

### Gestión de Productos
- CRUD completo de productos con código único
- Ubicación en almacén (zona, estante, nivel)
- Unidades de medida configurables (UNIDAD, CAJA, BOLSA, QUINTAL, etc.)
- Precios de compra y venta con cálculo de margen
- Control de stock (actual, mínimo, máximo)

### Gestión de Proveedores
- CRUD completo con datos de empresa boliviana (NIT)
- Persona de contacto, teléfono, email y dirección
- Búsqueda por nombre, NIT o contacto
- Historial de productos por proveedor

### Movimientos de Inventario
- **Entrada**: Registro de compras a proveedores
- **Salida**: Registro de ventas o despachos
- **Ajuste**: Correcciones por inventario físico
- **Devolución**: Registro de mercadería devuelta
- Transacciones atómicas (movimiento + actualización de stock)
- Trazabilidad completa (usuario, fecha, referencia)

### Sistema de Alertas
- Alertas automáticas de stock bajo
- Alertas de sobre-stock
- Detección de productos sin existencia
- Niveles de urgencia (CRÍTICO, ALTO, MEDIO)
- Verificación al iniciar el sistema

### Reportes
- Valor total del inventario en tiempo real
- Movimientos por rango de fechas
- Productos con stock bajo
- Productos con sobre-stock
- Historial completo de movimientos

---

## Arquitectura

```
com.carloscartagena.inventario/
├── Main.java                    # Punto de entrada, banner, verificaciones
├── config/
│   └── DatabaseConfig.java      # Singleton - Pool HikariCP
├── model/
│   ├── Producto.java            # Entidad producto con gestión de stock
│   ├── Proveedor.java           # Entidad proveedor (NIT, contacto)
│   ├── MovimientoInventario.java # Movimiento (ENTRADA/SALIDA/AJUSTE/DEVOLUCION)
│   └── AlertaStock.java         # Alerta de stock con niveles de urgencia
├── dao/
│   ├── ProductoDAO.java         # CRUD + búsquedas especializadas
│   ├── ProveedorDAO.java        # CRUD + búsqueda
│   └── MovimientoDAO.java       # Registro transaccional + consultas
├── service/
│   └── InventarioService.java   # Lógica de negocio principal
└── ui/
    └── MenuPrincipal.java       # Interfaz de consola interactiva
```

### Patrones de Diseño
- **DAO (Data Access Object)**: Separación de acceso a datos
- **Service Layer**: Lógica de negocio centralizada
- **Singleton**: Pool de conexiones (thread-safe)
- **Transacciones atómicas**: Consistencia en movimientos de stock

---

## Tecnologías

| Tecnología | Versión | Propósito |
|-----------|---------|-----------|
| Java | 17 | Lenguaje principal (text blocks, switch expressions) |
| MySQL | 8.0+ | Base de datos relacional |
| mysql-connector-j | 8.2.0 | Driver JDBC para MySQL |
| HikariCP | 5.1.0 | Pool de conexiones de alto rendimiento |
| Logback | 1.4.14 | Sistema de logging |
| JUnit 5 | 5.10.1 | Framework de testing |
| Maven | 3.9+ | Gestión de dependencias y build |

---

## Requisitos Previos

- **Java 17** o superior
- **MySQL 8.0** o superior
- **Maven 3.9** o superior

---

## Instalación y Configuración

### 1. Clonar el repositorio

```bash
git clone https://github.com/carloscartagena/sistema-inventario-java.git
cd sistema-inventario-java
```

### 2. Crear la base de datos

```bash
mysql -u root -p < src/main/resources/schema.sql
```

### 3. Configurar la conexión

Editar `src/main/resources/database.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/inventario_db?useSSL=false&serverTimezone=America/La_Paz
db.username=root
db.password=tu_password
```

### 4. Compilar el proyecto

```bash
mvn clean package -DskipTests
```

### 5. Ejecutar

```bash
java -jar target/sistema-inventario-1.0.0.jar
```

O con Maven:

```bash
mvn exec:java -Dexec.mainClass="com.carloscartagena.inventario.Main"
```

---

## Base de Datos

### Diagrama de Tablas

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────────────┐
│   categorias    │    │   proveedores    │    │  movimientos_inventario │
├─────────────────┤    ├──────────────────┤    ├─────────────────────────┤
│ id (PK)         │    │ id (PK)          │    │ id (PK)                 │
│ nombre          │    │ nombre           │    │ producto_id (FK)        │
│ descripcion     │    │ nit              │    │ tipo (ENUM)             │
│ activo          │    │ contacto         │    │ cantidad                │
│ fecha_creacion  │    │ telefono         │    │ stock_anterior          │
└────────┬────────┘    │ email            │    │ stock_nuevo             │
         │             │ direccion        │    │ motivo                  │
         │             │ ciudad           │    │ referencia              │
         │             └────────┬─────────┘    │ usuario                 │
         │                      │              │ fecha                   │
         ▼                      ▼              └─────────────────────────┘
┌──────────────────────────────────────────┐
│              productos                    │
├──────────────────────────────────────────┤
│ id (PK)                                  │
│ codigo (UNIQUE)                          │
│ nombre                                   │
│ categoria_id (FK → categorias)           │
│ proveedor_id (FK → proveedores)          │
│ precio_compra | precio_venta             │
│ stock_actual | stock_minimo | stock_maximo│
│ ubicacion_almacen                        │
│ unidad_medida                            │
└──────────────────────────────────────────┘
```

### Datos de Prueba Incluidos
- **8 Categorías**: Electrónica, Ferretería, Alimentos, Limpieza, Papelería, Textiles, Automotriz, Farmacia
- **5 Proveedores bolivianos**: Con NIT, dirección y contacto reales
- **20 Productos**: Distribuidos en todas las categorías
- **10 Movimientos de ejemplo**: Entradas, salidas, ajustes y devoluciones

---

## Uso del Sistema

### Menú Principal

```
══════════════════════════════════════════════════════════════════
         SISTEMA DE INVENTARIO - MENÚ PRINCIPAL
══════════════════════════════════════════════════════════════════
  1. Productos (CRUD)
  2. Proveedores (CRUD)
  3. Movimientos (Entrada/Salida/Ajuste/Historial)
  4. Reportes
  0. Salir
──────────────────────────────────────────────────────────────────
```

### Ejemplo de Registro de Entrada

```
  ENTRADA DE MERCADERÍA
──────────────────────────────────────
  ID del producto: 1
  Cantidad: 50
  Motivo: Reposición de stock mensual
  Referencia (OC): OC-2024-100
  Usuario: admin
  ✔ Entrada registrada exitosamente.
  Stock: 25 → 75
```

---

## Autor

**Carlos Cartagena**

- GitHub: [@carloscartagena](https://github.com/carloscartagena)
- Ubicación: Bolivia

---

## Licencia

Este proyecto está bajo la licencia MIT. Consulte el archivo [LICENSE](LICENSE) para más detalles.
