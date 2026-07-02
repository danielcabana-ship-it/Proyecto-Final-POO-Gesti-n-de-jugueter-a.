# Toy Store Premium — Sistema de Gestión de Juguetería

![Java](https://img.shields.io/badge/Java-21-%23ED8B00?logo=openjdk)
![Maven](https://img.shields.io/badge/Maven-3.9-%23C71A36?logo=apachemaven)
![MariaDB](https://img.shields.io/badge/MariaDB-11.4-%23003545?logo=mariadb)
![Docker](https://img.shields.io/badge/Docker-Ready-%232496ED?logo=docker)
![License](https://img.shields.io/badge/License-MIT-green)

Sistema de escritorio para la gestion integral de una jugueteria. Desarrollado en **Java 21** con interfaz grafica **Swing** moderna (FlatDarkLaf), base de datos **MariaDB** y generacion de tickets en **PDF**. Implementa una arquitectura multicapa siguiendo el patron **DAO** y **MVC ligero**.

---

## Tabla de Contenidos

- [Caracteristicas](#caracteristicas)
- [Stack Tecnologico](#stack-tecnologico)
- [Arquitectura](#arquitectura)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Modelo de Datos](#modelo-de-datos)
- [Requisitos Previos](#requisitos-previos)
- [Instalacion y Ejecucion](#instalacion-y-ejecucion)
- [Guia de Uso](#guia-de-uso)
- [Pruebas](#pruebas)
- [Capturas de Pantalla](#capturas-de-pantalla)
- [Contribucion](#contribucion)
- [Licencia](#licencia)

---

## Caracteristicas

### Autenticacion y Seguridad
- Inicio de sesion con nombre de usuario o correo electronico
- Registro de nuevos usuarios con validacion de campos
- Contrasenas almacenadas con **hash SHA-256**
- Roles de usuario: `admin`, `vendedor`, `auditor`
- Sesion persistente durante toda la ejecucion

### Gestion de Productos
- CRUD completo (Crear, Leer, Actualizar, Eliminar)
- Campos: codigo, nombre, precio, stock, categoria, requiere baterias
- Control de stock en tiempo real

### Gestion de Clientes
- CRUD completo de clientes
- Registro con DNI, nombre, telefono y direccion
- Visualizacion en tabla con seleccion para ventas

### Punto de Venta (POS)
- Seleccion de cliente y producto desde comboboxes
- Agregar/quitar productos al carrito de compras
- Validacion de stock antes de confirmar
- Campo de cantidad con filtro numerico
- Calculo automatico del subtotal y total
- **Transaccion atomica**: registro de venta + actualizacion de stock + descuento de inventario
- **Rollback** automatico ante cualquier fallo

### Generacion de Tickets PDF
- Ticket en formato PDF de 80 mm (tamano termico)
- Encabezado con datos de la tienda
- Detalle de productos: nombre, cantidad, precio unitario, subtotal
- Total general y agradecimiento
- **Vista previa** del ticket antes de imprimir
- **Impresion** directa mediante `PrinterJob`

### Historial de Ventas
- Visualizacion de todas las ventas registradas
- Detalle de cada venta con productos, cantidades y subtotales
- Eliminacion de ventas con **restauracion automatica de stock**
- Doble clic para ver detalles completos

### Interfaz Moderna
- Tema oscuro **FlatDarkLaf** (FlatLaf 3.4)
- Botones redondeados con estilos consistentes
- Navegacion mediante **CardLayout** con barra lateral
- Dialogos modales para operaciones criticas
- Confirmaciones antes de eliminar registros

---

## Stack Tecnologico

| Capa | Tecnologia | Version |
|------|-----------|---------|
| **Lenguaje** | Java (JDK) | 21 |
| **Build** | Apache Maven | 3.9+ |
| **GUI** | Java Swing + FlatLaf | 3.4.1 |
| **Base de Datos** | MariaDB (Docker) | 11.4 |
| **Conector BD** | MariaDB JDBC Client | 3.1.4 |
| **PDF** | OpenPDF + Apache PDFBox | 2.0.2 / 3.0.2 |
| **Pruebas** | JUnit 5 (Jupiter) | 5.11.0 |
| **Contenedor** | Docker / Docker Compose | — |
| **IDE** | IntelliJ IDEA / Eclipse / VSCode | — |

---

## Arquitectura

El proyecto sigue una **arquitectura multicapa** con separacion clara de responsabilidades:

```
+-----------------------------------------------------------+
|                    VIEWS (Swing)                          |
|   LoginView . MainView . ProductosView . ClientesView     |
|                    VentasView                             |
+-----------------------------------------------------------+
|                    MODELS (POJOs)                         |
|   Producto . Cliente . Usuario . Venta . DetalleVenta    |
+-----------------------------------------------------------+
|                    DAO (Data Access)                      |
|   ProductoDAO . ClienteDAO . UsuarioDAO . VentaDAO       |
+-----------------------------------------------------------+
|                    DATABASE                               |
|   ConexionDB (MariaDB) . Session (Estado global)          |
+-----------------------------------------------------------+
|                    UTIL                                   |
|   SecurityUtils (SHA-256) . TicketGenerator (PDF)        |
+-----------------------------------------------------------+
```

### Patrones de Diseno Implementados

| Patron | Ubicacion | Descripcion |
|--------|-----------|-------------|
| **DAO** | `dao/` | Encapsula operaciones CRUD por tabla |
| **MVC ligero** | global | Models + Views + DAO como controlador |
| **Singleton** | `Session.java` | Estado global de sesion |
| **Factory Method** | vistas | Metodos helpers para crear componentes UI |
| **Strategy** | `MainView` | CardLayout para navegacion entre vistas |
| **Transaction Script** | `VentaDAO` | Transacciones atomicas con commit/rollback |

---

## Estructura del Proyecto

```
Proyecto-Final-POO-Gesti-n-de-jugueter-a/
|
+-- Proyecto-final-poo/                  # Modulo principal (Maven)
|   +-- pom.xml                          # Configuracion de dependencias y build
|   +-- docker-compose.yml               # Base de datos MariaDB en Docker
|   +-- run.bat / run.sh                 # Scripts de ejecucion
|   |
|   +-- src/
|       +-- main/
|       |   +-- java/xyz/jugueteria/
|       |   |   +-- main/
|       |   |   |   +-- Main.java                  # Punto de entrada
|       |   |   +-- views/
|       |   |   |   +-- LoginView.java             # Pantalla de inicio de sesion
|       |   |   |   +-- MainView.java              # Dashboard con navegacion
|       |   |   |   +-- ProductosView.java         # CRUD de productos
|       |   |   |   +-- ClientesView.java          # CRUD de clientes
|       |   |   |   +-- VentasView.java            # POS + Historial
|       |   |   +-- models/
|       |   |   |   +-- Producto.java              # Modelo de producto
|       |   |   |   +-- Cliente.java               # Modelo de cliente
|       |   |   |   +-- Usuario.java               # Modelo de usuario
|       |   |   |   +-- Venta.java                 # Modelo de venta (cabecera)
|       |   |   |   +-- DetalleVenta.java          # Modelo de detalle de venta
|       |   |   +-- dao/
|       |   |   |   +-- ProductoDAO.java           # CRUD productos
|       |   |   |   +-- ClienteDAO.java            # CRUD clientes
|       |   |   |   +-- UsuarioDAO.java            # Autenticacion y registro
|       |   |   |   +-- VentaDAO.java              # Ventas transaccionales
|       |   |   +-- database/
|       |   |   |   +-- ConexionDB.java            # Pool de conexiones MariaDB
|       |   |   |   +-- Session.java               # Sesion del usuario logueado
|       |   |   +-- util/
|       |   |       +-- SecurityUtils.java          # Hashing SHA-256
|       |   |       +-- TicketGenerator.java        # Generacion de tickets PDF
|       |   +-- resources/
|       |       +-- config.properties               # Configuracion de BD
|       |       +-- dump-proyecto_finall_poo-*.sql  # Backup de base de datos
|       +-- test/
|           +-- java/.../AppTest.java               # Prueba de conexion
|
+-- .gitignore
+-- README.md
```

---

## Modelo de Datos

### Diagrama Entidad-Relacion

```
+---------------+       +------------------+       +----------------+
|  categorias   |       |   productos      |       | detalle_ventas |
+---------------+       +------------------+       +----------------+
| PK id_cat     |--1:N--| FK id_categoria  |       | PK id_detalle  |
| nombre        |       | PK codigo        |--1:N--| FK id_venta    |
| descripcion   |       | nombre           |       | FK id_product  |
+---------------+       | precio           |       | cantidad       |
                        | stock            |       | precio_unit    |
+---------------+       | req_baterias     |       | subtotal       |
|  clientes     |       +------------------+       +----------------+
+---------------+                                        |
| PK id_clie    |--1:N--+                               |
| dni           |       |                               |
| nombre        |       |                               |
| telefono      |       |                               |
| direccion     |       |                               |
+---------------+       |       +---------------+       |
                        |       |   ventas      |       |
+---------------+       |       +---------------+       |
|  usuarios     |       +--1:N--| PK id_venta   |--1:N--+
+---------------+       |       | FK id_clie    |
| PK id_usuar   |       |       | FK id_usuar   |
| nombre        |       |       | fecha_venta   |
| username      |       |       | total         |
| email         |       |       +---------------+
| password      |       |
| rol           |       |
+---------------+       |
```

### Tablas

| Tabla | Columnas Clave | Restricciones |
|-------|---------------|---------------|
| `categorias` | `id_categoria` (PK), `nombre` (UNIQUE) | --- |
| `clientes` | `id_cliente` (PK), `dni` (UNIQUE) | --- |
| `productos` | `codigo` (PK), `precio >= 0`, `stock >= 0` | FK -> `categorias` |
| `usuarios` | `id_usuario` (PK), `username` (UNIQUE), `email` (UNIQUE) | `rol IN ('admin','vendedor','auditor')` |
| `ventas` | `id_venta` (PK), `total >= 0` | FK -> `clientes`, `usuarios` |
| `detalle_ventas` | `id_detalle` (PK), `cantidad > 0` | FK -> `ventas` (CASCADE DELETE), `productos` |

---

## Requisitos Previos

- **Java JDK 21** o superior
- **Apache Maven 3.9+**
- **Docker Desktop**
- **Git** (opcional)

Verificar instalacion:

```bash
java -version
mvn -version
docker --version
docker compose version
```

---

## Instalacion y Ejecucion

### 1. Clonar el repositorio

```bash
git clone https://github.com/tu-usuario/toy-store-premium.git
cd toy-store-premium/Proyecto-final-poo
```

### 2. Iniciar la base de datos (Docker)

```bash
docker compose up -d
```

Esto levanta MariaDB 11.4 en el puerto `3307` con la base de datos `proyecto_finall_poo` y los datos de semilla precargados.

### 3. Compilar y ejecutar (automatico)

**Windows:**
```bash
run.bat
```

**Linux/Mac:**
```bash
chmod +x run.sh
./run.sh
```

### 4. O manualmente paso a paso

```bash
# Compilar el proyecto (omitiendo pruebas)
mvn clean package -DskipTests

# Ejecutar la aplicacion
java -jar target/Proyecto-final-poo-0.0.1-SNAPSHOT.jar
```

### 5. Credenciales por defecto

| Usuario | Contrasena | Rol |
|---------|-----------|-----|
| `admin` | `admin` | Administrador |
| `gonzalo` | `123456` | Administrador |
| `gonzaloCZ` | `123456` | Vendedor |

---

## Guia de Uso

### Pantalla de Login
- Ingrese su nombre de usuario o correo electronico
- Escriba su contrasena y presione **Iniciar Sesion**
- Use **Registrarse** para crear una nueva cuenta

### Dashboard Principal
- Panel lateral con acceso a: **Productos**, **Clientes**, **Ventas**
- Boton **Cerrar Sesion** en la parte inferior
- Informacion del usuario logueado en la cabecera

### Gestion de Productos
1. Complete los campos: nombre, precio, stock, categoria, requiere baterias
2. Presione **Agregar Producto** para registrar
3. Seleccione una fila de la tabla y presione **Eliminar Producto** para borrar
4. Use **Actualizar** para refrescar la tabla

### Gestion de Clientes
1. Complete DNI, nombre, telefono y direccion
2. Presione **Agregar Cliente** para registrar
3. Seleccione y presione **Eliminar Cliente** para borrar

### Punto de Venta (POS)
1. Seleccione un **Cliente** del desplegable
2. Seleccione un **Producto** y especifique la **cantidad**
3. Presione **Agregar al Carrito** --- el stock se valida automaticamente
4. Revise los detalles en la tabla del carrito
5. Presione **Finalizar Venta** para completar la transaccion
6. Se generara un **PDF** con el ticket --- puede imprimirlo o cerrar la vista previa

### Historial de Ventas
- Cambie a la pestana **Historial** para ver todas las ventas
- Haga **doble clic** sobre una venta para ver sus detalles
- Seleccione y presione **Eliminar Venta** para anularla (el stock se restaura)

---

## Pruebas

Ejecutar la suite de pruebas unitarias:

```bash
mvn test
```

El proyecto incluye una prueba de conexion a la base de datos que verifica que el contenedor de MariaDB este accesible.

---

## Capturas de Pantalla

> *(Agregue aqui capturas de pantalla de la aplicacion en ejecucion)*

| Pantalla | Vista |
|----------|-------|
| Login | ![Login](screenshots/login.png) |
| Dashboard | ![Dashboard](screenshots/dashboard.png) |
| Productos | ![Productos](screenshots/productos.png) |
| Clientes | ![Clientes](screenshots/clientes.png) |
| POS | ![Ventas](screenshots/ventas.png) |
| Ticket PDF | ![Ticket](screenshots/ticket.png) |

---

## Contribucion

Las contribuciones son bienvenidas. Para cambios importantes:

1. **Fork** el repositorio
2. Cree una **rama** para su caracteristica (`git checkout -b feature/amazing-feature`)
3. **Commit** sus cambios (`git commit -m 'Add amazing feature'`)
4. **Push** a la rama (`git push origin feature/amazing-feature`)
5. Abra un **Pull Request**

### Guia de Estilo
- Siga la convencion de nomenclatura de Java (camelCase, PascalCase)
- Mantenga la arquitectura de capas (Views -> DAO -> Models)
- Use los helpers de UI existentes para mantener consistencia visual
- Agregue pruebas para nuevas funcionalidades

---

## Licencia

Distribuido bajo la licencia **MIT**.

---

## Autores

- **Gonzalo** --- *Desarrollo principal*

---

## Agradecimientos

- [FlatLaf](https://www.formdev.com/flatlaf/) --- Look and Feel moderno para Swing
- [OpenPDF](https://github.com/LibrePDF/OpenPDF) --- Libreria de generacion de PDF
- [Apache PDFBox](https://pdfbox.apache.org/) --- Renderizado y visualizacion de PDF
- [MariaDB](https://mariadb.org/) --- Base de datos relacional
- Proyecto academico del curso **Programacion Orientada a Objetos**
