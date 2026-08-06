/****** procedures ******/

CREATE PROCEDURE `usp_historialPedidosPorUsuario`(IN idUsuario INT)
BEGIN
    SELECT 
        p.id_pedido,
        p.fecha,
        p.fecha_atendido,
        p.fecha_enviado,
        p.total,
        p.estado,
        comp.numero AS numero_comprobante,
		pa.metodo,
        d.id_detalle,
        pr.nom_producto,
        c.nom_categoria,
        d.cantidad,
        d.precio,
        d.subtotal
    FROM pedido p
    INNER JOIN detalle_pedido d 
        ON p.id_pedido = d.id_pedido
    INNER JOIN producto pr 
        ON d.id_producto = pr.id_producto
    INNER JOIN categoria c 
        ON pr.id_categoria = c.id_categoria
	LEFT JOIN (
        SELECT id_pedido, metodo
        FROM pago
        WHERE estado = 'PAGADO'
        GROUP BY id_pedido, metodo
    ) pa
        ON pa.id_pedido = p.id_pedido
	LEFT JOIN comprobante comp
        ON comp.id_pedido = p.id_pedido
    WHERE p.id_usuario = idUsuario
    ORDER BY p.fecha DESC;
END;

CREATE PROCEDURE `usp_ia_productos_baja_rotacion`()
BEGIN

SELECT 

p.id_producto,

p.nom_producto,
p.stock,
p.precio,

COUNT(d.id_producto) AS total_ventas

FROM producto p

LEFT JOIN detalle_pedido d 

ON p.id_producto = d.id_producto

GROUP BY p.id_producto, p.nom_producto

HAVING total_ventas BETWEEN 1 AND 2

ORDER BY total_ventas ASC
LIMIT 3;

END;

CREATE PROCEDURE `usp_ia_productos_bajo_stock`()
BEGIN

SELECT 

id_producto,

nom_producto,

stock,

precio

FROM producto

WHERE stock <= 5

ORDER BY stock ASC
LIMIT 3;

END;

CREATE PROCEDURE `usp_ia_productos_sin_ventas`()
BEGIN

SELECT 

p.id_producto,

p.nom_producto,

p.stock,

p.precio

FROM producto p

LEFT JOIN detalle_pedido d 

ON p.id_producto = d.id_producto

WHERE d.id_producto IS NULL
LIMIT 3;

END;

CREATE PROCEDURE `usp_listaPedidos`()
BEGIN
    SELECT 
        p.id_pedido,
        p.fecha,
        p.fecha_atendido,
        p.fecha_enviado,
        p.total,
        p.estado,
        comp.numero AS numero_comprobante,
        u.nombre AS nombre_cliente,
        u.email AS correo_cliente,
        d.id_detalle,
        pr.nom_producto,
        c.nom_categoria,
        d.cantidad,
        d.precio,
        d.subtotal
    FROM pedido p
    
    INNER JOIN usuario u 
        ON p.id_usuario = u.id
    INNER JOIN detalle_pedido d 
        ON p.id_pedido = d.id_pedido
    INNER JOIN producto pr 
        ON d.id_producto = pr.id_producto
    INNER JOIN categoria c 
        ON pr.id_categoria = c.id_categoria
    LEFT JOIN comprobante comp 
        ON comp.id_pedido = p.id_pedido  
    ORDER BY p.fecha DESC;
END;

CREATE PROCEDURE `usp_listarProductos`()
begin

	SELECT p.id_producto, p.nom_producto, p.precio, p.descripcion, p.ruta_imagen, p.stock, c.id_categoria, c.nom_categoria, m.id_marca, m.nom_marca, pr.id_proveedor, pr.nom_proveedor

    FROM producto p

    INNER JOIN categoria c ON p.id_categoria = c.id_categoria

    INNER JOIN marca m ON p.id_marca = m.id_marca

    INNER JOIN proveedor pr ON p.id_proveedor = pr.id_proveedor

    ORDER BY p.nom_producto;

end;

CREATE PROCEDURE `usp_obtenerComprobante`(IN p_idPedido BIGINT)
BEGIN
    SELECT 
    c.numero,
    c.fecha AS fecha_comprobante,
    c.tipo,
    p.id_pedido,
    p.fecha AS fecha_pedido,
    p.total,
    pa.metodo,
    pr.nom_producto,
    d.cantidad,
    d.precio,
    d.subtotal
FROM pedido p
INNER JOIN comprobante c 
    ON c.id_pedido = p.id_pedido
INNER JOIN detalle_pedido d 
    ON p.id_pedido = d.id_pedido
INNER JOIN producto pr 
    ON d.id_producto = pr.id_producto
LEFT JOIN (
    SELECT id_pedido, metodo
    FROM pago
    WHERE id_pedido = p_idPedido
    ORDER BY fecha DESC
    LIMIT 1
) pa 
ON pa.id_pedido = p.id_pedido
WHERE p.id_pedido = p_idPedido;
END;

CREATE PROCEDURE `usp_porcentajeVentasPorCategoria`()
BEGIN

select c.id_categoria, c.nom_categoria, sum(d.subtotal) as total

from detalle_pedido d

inner join producto pr on pr.id_producto = d.id_producto

inner join categoria c on c.id_categoria = pr.id_categoria

group by c.id_categoria;

END;

CREATE PROCEDURE `usp_porcentajeVentasPorCategoriaMesAnio`(IN mes INT, IN anio INT)
BEGIN

select c.id_categoria, c.nom_categoria, sum(d.subtotal) as total

from pedido p

inner join detalle_pedido d on p.id_pedido = d.id_pedido

inner join producto pr on pr.id_producto = d.id_producto

inner join categoria c on c.id_categoria = pr.id_categoria

WHERE YEAR(p.fecha) = anio

AND (mes = 0 OR MONTH(p.fecha) = mes)

group by c.id_categoria;

END;

CREATE PROCEDURE `usp_top10CategoriasMasVendidas`()
BEGIN

SELECT c.id_categoria, c.nom_categoria, COUNT(*) as cantidad

from detalle_pedido d

inner join producto pr on pr.id_producto = d.id_producto

inner join categoria c ON c.id_categoria = pr.id_categoria

group by c.id_categoria 

order by cantidad desc

LIMIT 10;

END;

CREATE PROCEDURE `usp_top10CategoriasMasVendidasMesAnio`(IN mes INT, IN anio INT)
BEGIN

    SELECT c.id_categoria, c.nom_categoria, COUNT(*) AS cantidad

    FROM pedido p

    INNER JOIN detalle_pedido d ON p.id_pedido = d.id_pedido

    INNER JOIN producto pr on pr.id_producto = d.id_producto

	INNER JOIN categoria c ON c.id_categoria = pr.id_categoria

    WHERE YEAR(p.fecha) = anio

	AND (mes = 0 OR MONTH(p.fecha) = mes)

    GROUP BY c.id_categoria

    ORDER BY cantidad DESC

    LIMIT 10;

END;

CREATE PROCEDURE `usp_top10ProductosMasGanancia`()
BEGIN

SELECT pe.id_producto, pr.nom_producto, sum(total) as total

from pedido pe

inner join producto pr on pe.id_producto = pr.id_producto

group by pe.id_producto 

order by total desc

LIMIT 10;

END;

CREATE PROCEDURE `usp_top10ProductosMasVendidos`()
BEGIN

SELECT pe.id_producto, pr.nom_producto, sum(pe.cantidad) as cantidad
from detalle_pedido pe
inner join producto pr on pe.id_producto = pr.id_producto
group by pe.id_producto, pr.nom_producto
order by cantidad desc
LIMIT 10;

END;

CREATE PROCEDURE `usp_top10ProductosMasVendidosMesAnio`(IN p_mes INT, IN p_anio INT)
BEGIN

    SELECT d.id_producto, pr.nom_producto, SUM(d.cantidad) AS conta

	FROM pedido p

	INNER JOIN detalle_pedido d ON p.id_pedido = d.id_pedido

	INNER JOIN producto pr ON pr.id_producto = d.id_producto

	WHERE YEAR(p.fecha) = p_anio 

    AND (p_mes = 0 OR MONTH(p.fecha) = p_mes)

	GROUP BY pr.id_producto

    ORDER BY conta DESC

    LIMIT 10;

END;

CREATE PROCEDURE `usp_top10UsuariosCompradores`(
    IN p_mes INT,
    IN p_anio INT
)
BEGIN
    SELECT 
        p.id_usuario,
        u.nombre,
        u.apellido,
        u.email,
        COUNT(DISTINCT p.id_pedido)  AS total_pedidos,
        SUM(dp.cantidad)             AS total_unidades,
        SUM(dp.subtotal)             AS total_gastado
    FROM pedido p
    INNER JOIN detalle_pedido dp ON p.id_pedido = dp.id_pedido
    INNER JOIN usuario u ON p.id_usuario = u.id
    WHERE (p_mes = 0 OR MONTH(p.fecha) = p_mes)
      AND YEAR(p.fecha) = p_anio
    GROUP BY p.id_usuario, u.nombre, u.apellido, u.email
    ORDER BY total_gastado DESC
    LIMIT 10;
END;

CREATE PROCEDURE `usp_TotalPedidos`()
BEGIN

    SELECT SUM(total) AS total FROM pedido;

END;

CREATE PROCEDURE `usp_TotalPedidosMesAnio`(IN mes INT, IN anio INT)
BEGIN

    SELECT SUM(total) AS total

    FROM pedido p

    WHERE YEAR(p.fecha) = anio

	AND (mes = 0 OR MONTH(p.fecha) = mes);

END;

CREATE PROCEDURE `usp_TotalCosto`()
BEGIN
    SELECT COALESCE(SUM(dp.cantidad * doc.costo_unitario), 0) AS total_costo
    FROM detalle_pedido dp
    INNER JOIN producto p ON dp.id_producto = p.id_producto
    LEFT JOIN (
        SELECT id_producto, costo_unitario
        FROM detalle_orden_compra
        WHERE (id_producto, id_detalle_compra) IN (
            SELECT id_producto, MAX(id_detalle_compra)
            FROM detalle_orden_compra
            GROUP BY id_producto
        )
    ) doc ON p.id_producto = doc.id_producto;
END;

CREATE PROCEDURE `usp_TotalCostoMesAnio`(IN mes INT, IN anio INT)
BEGIN
    SELECT COALESCE(SUM(dp.cantidad * doc.costo_unitario), 0) AS total_costo
    FROM pedido p
    INNER JOIN detalle_pedido dp ON p.id_pedido = dp.id_pedido
    INNER JOIN producto pr ON dp.id_producto = pr.id_producto
    LEFT JOIN (
        SELECT id_producto, costo_unitario
        FROM detalle_orden_compra
        WHERE (id_producto, id_detalle_compra) IN (
            SELECT id_producto, MAX(id_detalle_compra)
            FROM detalle_orden_compra
            GROUP BY id_producto
        )
    ) doc ON pr.id_producto = doc.id_producto
    WHERE YEAR(p.fecha) = anio
    AND (mes = 0 OR MONTH(p.fecha) = mes);
END;

CREATE PROCEDURE `usp_GananciaTotal`()
BEGIN
    SELECT 
        COALESCE(SUM(dp.precio * dp.cantidad), 0) AS total_ventas,
        COALESCE(SUM(COALESCE(doc.costo_unitario, 0) * dp.cantidad), 0) AS total_costo,
        COALESCE(SUM((dp.precio * dp.cantidad) - COALESCE(doc.costo_unitario * dp.cantidad, 0)), 0) AS ganancia
    FROM detalle_pedido dp
    LEFT JOIN (
        SELECT id_producto, costo_unitario
        FROM detalle_orden_compra
        WHERE (id_producto, id_detalle_compra) IN (
            SELECT id_producto, MAX(id_detalle_compra)
            FROM detalle_orden_compra
            GROUP BY id_producto
        )
    ) doc ON dp.id_producto = doc.id_producto;
END;

CREATE PROCEDURE `usp_GananciaTotalMesAnio`(IN mes INT, IN anio INT)
BEGIN
    SELECT 
        COALESCE(SUM(dp.precio * dp.cantidad), 0) AS total_ventas,
        COALESCE(SUM(COALESCE(doc.costo_unitario, 0) * dp.cantidad), 0) AS total_costo,
        COALESCE(SUM((dp.precio * dp.cantidad) - COALESCE(doc.costo_unitario * dp.cantidad, 0)), 0) AS ganancia
    FROM pedido p
    INNER JOIN detalle_pedido dp ON p.id_pedido = dp.id_pedido
    LEFT JOIN (
        SELECT id_producto, costo_unitario
        FROM detalle_orden_compra
        WHERE (id_producto, id_detalle_compra) IN (
            SELECT id_producto, MAX(id_detalle_compra)
            FROM detalle_orden_compra
            GROUP BY id_producto
        )
    ) doc ON dp.id_producto = doc.id_producto
    WHERE YEAR(p.fecha) = anio
    AND (mes = 0 OR MONTH(p.fecha) = mes);
END;

CREATE PROCEDURE `usp_tendencia_ventas_categoria`(IN meses_atras INT)
BEGIN
  SELECT 
    c.id_categoria,
    c.nom_categoria AS categoria,
    DATE_FORMAT(p.fecha, '%Y-%m') AS mes,
    SUM(dp.cantidad) AS unidades_vendidas,
    SUM(dp.subtotal) AS monto_vendido
  FROM detalle_pedido dp
  INNER JOIN pedido p ON p.id_pedido = dp.id_pedido
  INNER JOIN producto pr ON pr.id_producto = dp.id_producto
  INNER JOIN categoria c ON c.id_categoria = pr.id_categoria
  WHERE p.fecha >= DATE_SUB(CURDATE(), INTERVAL meses_atras MONTH)
  GROUP BY c.id_categoria, c.nom_categoria, DATE_FORMAT(p.fecha, '%Y-%m')
  ORDER BY c.nom_categoria, mes;
END;

CREATE PROCEDURE `usp_tendencia_ventas_marca`(IN meses_atras INT)
BEGIN
  SELECT 
    m.id_marca,
    m.nom_marca AS marca,
    DATE_FORMAT(p.fecha, '%Y-%m') AS mes,
    SUM(dp.cantidad) AS unidades_vendidas,
    SUM(dp.subtotal) AS monto_vendido
  FROM detalle_pedido dp
  INNER JOIN pedido p ON p.id_pedido = dp.id_pedido
  INNER JOIN producto pr ON pr.id_producto = dp.id_producto
  INNER JOIN marca m ON m.id_marca = pr.id_marca
  WHERE p.fecha >= DATE_SUB(CURDATE(), INTERVAL meses_atras MONTH)
  GROUP BY m.id_marca, m.nom_marca, DATE_FORMAT(p.fecha, '%Y-%m')
  ORDER BY m.nom_marca, mes;
END;

CREATE PROCEDURE `usp_concentracion_marca`()
BEGIN
  SELECT 
    m.nom_marca AS marca,
    SUM(dp.subtotal) AS monto_vendido,
    ROUND(SUM(dp.subtotal) * 100.0 / (SELECT SUM(subtotal) FROM detalle_pedido), 2) AS porcentaje_participacion
  FROM detalle_pedido dp
  INNER JOIN producto pr ON pr.id_producto = dp.id_producto
  INNER JOIN marca m ON m.id_marca = pr.id_marca
  GROUP BY m.nom_marca
  ORDER BY monto_vendido DESC;
END;