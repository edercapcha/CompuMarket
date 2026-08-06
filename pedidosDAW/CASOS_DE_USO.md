# Casos de Uso - Sistema PEDIDOSDAW

## Descripción General
El sistema **PEDIDOSDAW** es una plataforma de gestión de pedidos y productos que permite a los usuarios realizar compras, mientras que administradores gestionan productos, categorías, marcas y proveedores. El sistema incluye funcionalidades analíticas avanzadas y características de inteligencia artificial.

---

## Casos de Uso

### 1. **Registrar Usuario**
**Actor:** Usuario no autenticado  
**Descripción:** El usuario se registra en el sistema proporcionando sus credenciales (nombre, email, contraseña).  
**Precondición:** El usuario no tiene cuenta registrada.  
**Flujo Principal:**
- El usuario accede al formulario de registro
- Ingresa nombre, email y contraseña
- El sistema valida los datos y crea la cuenta
- Se asigna un rol por defecto al usuario
- Se confirma el registro exitoso

**Postcondición:** El usuario está registrado y puede iniciar sesión.

---

### 2. **Listar Productos**
**Actor:** Usuario autenticado / Administrador  
**Descripción:** El usuario visualiza el catálogo completo de productos disponibles.  
**Precondición:** El usuario está autenticado.  
**Flujo Principal:**
- El usuario solicita el listado de productos
- El sistema obtiene todos los productos de la base de datos
- Se muestran los detalles: nombre, descripción, precio, stock, categoría, marca
- El usuario puede ver la información detallada de cada producto

**Postcondición:** Se muestra el catálogo de productos disponibles.

---

### 3. **Obtener Producto por ID**
**Actor:** Usuario autenticado / Administrador  
**Descripción:** El usuario visualiza los detalles específicos de un producto seleccionado.  
**Precondición:** El producto existe en el sistema.  
**Flujo Principal:**
- El usuario solicita un producto específico por su ID
- El sistema consulta la base de datos
- Se retorna la información completa del producto (descripción, precio, stock, proveedor, categoría, marca)

**Postcondición:** Se muestra la información del producto solicitado.

---

### 4. **Crear Pedido**
**Actor:** Usuario comprador  
**Descripción:** El usuario crea un pedido seleccionando productos del carrito.  
**Precondición:** El usuario está autenticado y tiene productos en el carrito.  
**Flujo Principal:**
- El usuario envía su carrito con los productos seleccionados
- El sistema valida la disponibilidad del stock
- Se crea un pedido con estado "Pendiente"
- Se genera el total del pedido sumando los subtotales
- Se registran los detalles del pedido (productos, cantidades, precios)
- Se confirma la creación del pedido

**Postcondición:** El pedido es creado y almacenado en la base de datos.

---

### 5. **Ver Historial de Pedidos**
**Actor:** Usuario comprador  
**Descripción:** El usuario visualiza el historial completo de sus pedidos realizados.  
**Precondición:** El usuario está autenticado y ha realizado al menos un pedido.  
**Flujo Principal:**
- El usuario solicita su historial de pedidos
- El sistema recupera todos los pedidos del usuario
- Se muestran los pedidos con: ID, fecha, total, estado, detalles de productos
- El usuario puede ver el estado de cada pedido (Pendiente, Atendido, Enviado)

**Postcondición:** Se muestra el historial de pedidos del usuario.

---

### 6. **Registrar Pago**
**Actor:** Usuario comprador  
**Descripción:** El usuario registra el pago de un pedido especificando el método de pago.  
**Precondición:** El pedido existe y está pendiente de pago.  
**Flujo Principal:**
- El usuario selecciona un pedido
- Especifica el método de pago (Tarjeta, Transferencia, Efectivo, etc.)
- El sistema registra el pago con estado "PENDIENTE"
- Se asocia el pago con el pedido correspondiente
- Se confirma el registro del pago

**Postcondición:** El pago está registrado en el sistema.

---

### 7. **Gestionar Productos (CRUD)**
**Actor:** Administrador  
**Descripción:** El administrador puede crear, editar y eliminar productos del catálogo.  
**Precondición:** El usuario tiene rol de administrador.  
**Flujo Principal:**
- **Crear:** Administrador ingresa nombre, descripción, precio, stock, categoría, marca, proveedor
- **Leer:** Visualiza todos los productos o uno específico
- **Actualizar:** Modifica cualquier atributo del producto
- **Eliminar:** Remueve el producto del sistema (si no tiene pedidos asociados)

**Postcondición:** Los cambios se persisten en la base de datos.

---

### 8. **Gestionar Categorías**
**Actor:** Administrador  
**Descripción:** El administrador crea, edita y elimina categorías de productos.  
**Precondición:** El usuario tiene rol de administrador.  
**Flujo Principal:**
- **Crear:** Ingresa nombre y descripción de categoría
- **Listar:** Visualiza todas las categorías
- **Actualizar:** Modifica nombre o descripción
- **Eliminar:** Remueve la categoría (si no tiene productos asociados)

**Postcondición:** Las categorías se actualizan correctamente.

---

### 9. **Obtener Estadísticas de Ventas**
**Actor:** Administrador / Gerente  
**Descripción:** El sistema genera reportes con los productos y categorías más vendidas.  
**Precondición:** Existen pedidos registrados en el sistema.  
**Flujo Principal:**
- **Top 10 Productos:** Obtiene los 10 productos más vendidos por cantidad
- **Top 10 Categorías:** Obtiene las 10 categorías más vendidas
- **Por Período:** Filtra estadísticas por mes y año específicos
- Se muestran gráficos y datos numéricos de ventas

**Postcondición:** Se generan reportes estadísticos.

---

### 10. **Generar Descripción de Producto con IA**
**Actor:** Administrador  
**Descripción:** El sistema utiliza inteligencia artificial para generar descripciones automáticas de productos.  
**Precondición:** El usuario ingresa datos básicos del producto (nombre, características).  
**Flujo Principal:**
- El administrador proporciona información del producto
- El sistema envía la solicitud al servicio de IA
- Se genera una descripción automática y coherente
- Se retorna la descripción generada

**Postcondición:** El producto tiene una descripción generada automáticamente.

---

### 11. **Identificar Productos con Baja Rotación**
**Actor:** Administrador  
**Descripción:** El sistema identifica productos que no se venden frecuentemente para optimizar inventario.  
**Precondición:** Existen registros de ventas en el sistema.  
**Flujo Principal:**
- El sistema analiza el histórico de ventas
- Identifica productos con baja rotación
- Se genera una lista de productos recomendados para revisión
- Se pueden tomar decisiones de descuento o eliminación

**Postcondición:** Se genera reporte de productos con baja rotación.

---

### 12. **Monitorear Stock y Productos Bajo Stock**
**Actor:** Administrador / Gerente de Inventario  
**Descripción:** El sistema identifica productos con stock bajo para reorden de proveedores.  
**Precondición:** Existen productos en el sistema.  
**Flujo Principal:**
- El sistema monitorea continuamente los niveles de stock
- Identifica productos por debajo del umbral mínimo
- Genera alertas de reorden
- Muestra lista de productos sin ventas (stock completo sin movimiento)
- Permite gestionar acciones de reorden con proveedores

**Postcondición:** Se generan alertas de stock bajo y productos sin ventas.

---

## Entidades Principales

| Entidad | Descripción |
|---------|------------|
| **Usuario** | Clientes registrados en el sistema con email y contraseña |
| **Producto** | Artículos disponibles para compra en el catálogo |
| **Categoría** | Clasificación de productos (ej: Electrónica, Ropa) |
| **Marca** | Fabricante del producto |
| **Proveedor** | Distribuidor que suministra los productos |
| **Pedido** | Orden de compra realizada por un usuario |
| **Detalle de Pedido** | Detalles de productos incluidos en un pedido |
| **Pago** | Registro de pagos asociados a pedidos |
| **Rol** | Tipos de usuarios (Admin, Cliente) |

---

## Flujos de Negocio Principales

### Flujo de Compra
1. Usuario se registra
2. Busca y selecciona productos
3. Crea un pedido con los productos seleccionados
4. Registra el pago del pedido
5. Visualiza su historial de pedidos

### Flujo de Administración
1. Administrador gestiona el catálogo (Productos, Categorías, Marcas, Proveedores)
2. Monitorea indicadores de stock
3. Analiza estadísticas de ventas
4. Utiliza IA para optimizar descripciones de productos
5. Identifica productos con bajo rendimiento

---

## Notas Técnicas
- **Backend:** Spring Boot con arquitectura MVC
- **Frontend:** Angular (puertos 4200 y 4201)
- **Base de Datos:** MySQL con migraciones Flyway
- **Seguridad:** Autenticación y autorización implementadas
- **IA:** Integración con servicios de IA para análisis y generación de descripciones

