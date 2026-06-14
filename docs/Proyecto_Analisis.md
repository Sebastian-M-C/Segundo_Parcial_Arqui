# Análisis y Documentación de la Tienda Virtual (App Android)

Este documento ha sido generado para ayudar a estudiar la arquitectura, los patrones de diseño y las clases utilizadas en el proyecto "Tienda Virtual". Puedes usar este archivo como contexto para Gemini u otras inteligencias artificiales, o como guía de estudio personal.

---

## 1. Descripción General del Proyecto
Esta es una aplicación móvil nativa de Android escrita en **Kotlin**. Utiliza **Jetpack Compose** para algunas partes de la interfaz y Views tradicionales para otras.

La aplicación sigue fielmente una **Arquitectura en 3 Capas (N-Tier Architecture)**, separando las responsabilidades de forma clara:
*   **Capa de Presentación (P):** Interfaz de usuario (Activities). Empiezan con la letra "P" (ej. `PUsuarioActivity`).
*   **Capa de Negocio (N):** Lógica del dominio, validaciones y reglas de negocio. Empiezan con la letra "N" (ej. `NUsuario`).
*   **Capa de Datos (D):** Persistencia, conexión a base de datos (SQLite y Firebase Firestore). Empiezan con la letra "D" o `DBHelper` (ej. `DUsuario`, `DPedido`).

Esta arquitectura asegura que la interfaz no hable directamente con la base de datos; todo pasa por la capa de negocio.

---

## 2. Patrones de Diseño Utilizados
El proyecto es rico en la aplicación de **Patrones de Diseño de Software (GoF)**. Los más destacados son:

### A. Patrón Strategy (Estrategia)
Se utiliza cuando se necesita intercambiar el comportamiento de un algoritmo en tiempo de ejecución.
*   **En la Base de Datos (Módulo Usuario - `DUsuario.kt`):**
    *   Existe una interfaz `EstrategiaBD`.
    *   Implementaciones: `SQLiteUsuarioBD` y `FirebaseUsuarioBD`.
    *   Contexto: `DUsuarioContexto`. Esto permite que la app guarde a un usuario en SQLite o en la nube de Firebase intercambiando la estrategia dinámicamente.
*   **En Validaciones (Módulo Producto - `NProducto.kt`):**
    *   Interfaz: `EstrategiaValidacionProducto`.
    *   Implementaciones: `EstrategiaValidacionBasica`, `EstrategiaValidacionAvanzada`, `EstrategiaValidacionPermisiva`.

### B. Patrón State (Estado)
Se utiliza para permitir que un objeto altere su comportamiento cuando su estado interno cambia.
*   **En Pedidos (Módulo Pedido - `NPedido.kt`):**
    *   Interfaz: `EstadoPedido`.
    *   Clases de Estado: `EstadoPendiente`, `EstadoProcesando`, `EstadoEnviado`, `EstadoEntregado`, `EstadoCancelado`.
    *   El pedido transita por estos estados, y cada estado define qué acciones son válidas (ej. un pedido "Cancelado" no puede pasar a "Enviado").

### C. Patrón Chain of Responsibility (Cadena de Responsabilidad)
Se usa para pasar una solicitud a lo largo de una cadena de manejadores.
*   **En Validaciones de Usuario (Módulo Usuario/validadores):**
    *   Clase abstracta: `ValidationHandler`.
    *   Eslabones: `ValidarDatosObligatorios`, `ValidarFormatoEmail`, `ValidarTelefono`.
    *   Antes de registrar un usuario en `NUsuario`, los datos pasan por esta cadena. Si uno falla, la cadena se rompe y devuelve un error. Si todos pasan, el usuario es válido.

---

## 3. Clases Principales, Métodos y Relaciones por Módulo

### 3.1 Módulo Usuario
Encargado del registro, inicio de sesión y gestión de clientes.
*   **`PUsuarioActivity`**: La pantalla (UI). Captura los datos de los TextField y llama a los métodos de la capa de Negocio.
*   **`NUsuario`**:
    *   Contiene la lógica. Construye la Cadena de Responsabilidad para validar los datos que llegan de la vista.
    *   Una vez validados, decide qué estrategia de Base de Datos usar (`SQLite` o `Firebase`) a través de `DUsuarioContexto` y manda a guardar/leer los datos.
*   **`DUsuario`**:
    *   Alberga las clases del patrón *Strategy* para guardar/autenticar usuarios tanto de manera local (SQLite) como en la nube (Firestore / FirebaseAuth).

### 3.2 Módulo Producto
Encargado de la gestión del catálogo de la tienda.
*   **`PProductoActivity`**: La interfaz donde el administrador puede crear, ver o editar productos.
*   **`NProducto`**:
    *   Aplica el patrón *Strategy* para las reglas de validación (por ejemplo, permitir guardar un producto sin stock si se usa la estrategia permisiva, pero bloquearlo si se usa la avanzada).
    *   Se comunica con `DProducto` para realizar el CRUD (Crear, Leer, Actualizar, Borrar).
*   **`DProducto`**: (Posiblemente usando `SQLiteOpenHelper`) Ejecuta las consultas SQL directas (`INSERT`, `SELECT`, `UPDATE`) a la tabla de productos.

### 3.3 Módulo Pedido y Detalles de Pedido
Maneja el carrito de compras y las órdenes de los clientes.
*   **`PPedidoActivity`**: Pantalla de carrito/facturación.
*   **`NPedido` / `NDetallePedido`**:
    *   Capa de negocio. `NPedido` aloja toda la lógica del patrón *State* (Pendiente -> Procesando -> Enviado).
    *   Calcula los totales sumando los detalles (`NDetallePedido`).
*   **`DPedido` / `DDetallePedido`**:
    *   Implementan `SQLiteOpenHelper` (las clases `PedidoDBHelper` y `DetallePedidoDBHelper`). Realizan la inserción y consulta en las tablas `pedidos` y `detalle_pedidos` respetando su relación de 1 a Muchos.

### 3.4 Módulo Categoría
Organización de los productos.
*   **`PCategoriaActivity`**, **`NCategoria`**, **`DCategoria` (`CategoriaDBHelper`)**: Siguen la estructura clásica de 3 capas para hacer un CRUD sencillo sobre los rubros/categorías de los productos.

### 3.5 Módulo Reportes
*   **`PReporteActivity`**: Pantalla que se encarga de llamar a las diferentes capas de negocio (Usuario, Pedido, Producto) para consolidar información y mostrar resúmenes gerenciales (ej. ventas totales, productos más vendidos).

---

## 4. Cómo se interrelacionan todas las partes (Flujo Típico)

1.  **Interacción del Usuario:** El usuario toca un botón en la UI, por ejemplo, "Registrar" en `PUsuarioActivity`.
2.  **Llamado a Negocio:** La Actividad instancia a `NUsuario` y le pasa los datos limpios (ej. `nUsuario.registrarUsuario(nombre, email, pass)`).
3.  **Lógica y Validaciones:** `NUsuario` hace uso de sus Patrones de Diseño (ej. arranca la Cadena de Responsabilidad). Si falla, retorna un "Error" a la Vista.
4.  **Llamado a Datos:** Si la lógica aprueba, `NUsuario` instancia a la capa de datos (`DUsuarioContexto`) y le inyecta la estrategia deseada (ej. `FirebaseUsuarioBD`).
5.  **Persistencia:** La clase de Datos inserta los valores en la Base de Datos.
6.  **Respuesta:** El éxito o fracaso sube en cascada: Datos -> Negocio -> Presentación. La Presentación muestra un mensaje Toast o navega a otra pantalla.
