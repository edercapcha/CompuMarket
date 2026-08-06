# Casos de Uso - Sistema de Pastelería

Este documento detalla los principales casos de uso identificados en el módulo de gestión de pedidos para el cliente.

## 1. Visualizar Historial de Compras
**Actor:** Cliente Autenticado
**Descripción:** El usuario accede a su perfil para revisar la lista cronológica de todos los pedidos realizados en la pastelería.
**Precondiciones:** El usuario debe haber iniciado sesión (`sesionIniciada === true`).
**Flujo Principal:**
1. El usuario navega a la sección "Mi Historial de Compras".
2. El sistema recupera la lista de pedidos asociados al ID del usuario.
3. El sistema muestra una lista de tarjetas con el ID del pedido, fecha y monto total.

## 2. Consultar Detalle de un Pedido Específico
**Actor:** Cliente Autenticado
**Descripción:** El usuario desea ver qué productos específicos compró en un pedido anterior, incluyendo cantidades y precios unitarios.
**Flujo Principal:**
1. Dentro del historial, el sistema despliega automáticamente (o mediante interacción) la tabla de detalles.
2. Se visualiza por cada producto: nombre, categoría, cantidad, precio unitario y subtotal.
3. El sistema muestra el total general del pedido en moneda local (PEN).

## 3. Seguimiento del Estado del Pedido
**Actor:** Cliente Autenticado
**Descripción:** El usuario verifica en qué etapa del proceso de entrega se encuentra su compra actual.
**Flujo Principal:**
1. El sistema evalúa el atributo `estado` del pedido.
2. Si el estado es **'P'**, se muestra como "Pendiente" (color naranja).
3. Si el estado es **'A'**, se muestra como "En preparación" (color info) y se visualiza la `fechaAtendido`.
4. Si el estado es **'E'**, se muestra como "Enviado" (color verde) y se visualiza la `fechaEnviado`.

## 4. Verificación de Método de Pago Utilizado
**Actor:** Cliente Autenticado
**Descripción:** El usuario consulta la modalidad bajo la cual realizó la transacción financiera de un pedido específico.
**Flujo Principal:**
1. El sistema verifica si el objeto pedido contiene información en el campo `metodo`.
2. Se muestra el texto correspondiente (ej. "Tarjeta", "Transferencia", etc.) en la cabecera del pedido para transparencia del usuario.

## 5. Gestión de Vista sin Pedidos (Empty State)
**Actor:** Cliente Autenticado
**Descripción:** El sistema debe informar adecuadamente al usuario cuando su cuenta no registra transacciones previas.
**Flujo Principal:**
1. El usuario accede al historial.
2. El sistema valida la longitud de `listaPedidos`.
3. Si la lista está vacía, el sistema oculta las tablas y muestra el mensaje: "Aún no has realizado compras".

---
*Documentación generada automáticamente basada en el componente PedidosUser.*
