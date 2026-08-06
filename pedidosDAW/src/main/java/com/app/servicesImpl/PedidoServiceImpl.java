package com.app.servicesImpl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.app.models.Pedido;
import com.app.models.PedidoDTO;
import com.app.models.PedidoHistorialDTO;
import com.app.models.PedidoUsuarioDTO; //sacar esta clase 
import com.app.models.Producto;
import com.app.repository.DetallePedidoRepository;
import com.app.models.CarritoItemDTO;
import com.app.models.DetallePedido;
import com.app.models.DetallePedidoUsuarioDTO;
import com.app.repository.PedidoRepository;
import com.app.repository.ProductoRepository;
import com.app.services.PedidoService;

import jakarta.transaction.Transactional;

import org.springframework.jdbc.core.JdbcTemplate;

@Service
public class PedidoServiceImpl implements PedidoService{
	
	@Autowired
	private PedidoRepository dao;
	
	@Autowired
	private DetallePedidoRepository detalleDao;
	
	@Autowired
	private ProductoRepository productoDao;
	
	@Autowired
	private JdbcTemplate jdbcTemplate;  // ← Inyección aquí en el Service
	
			
	@Transactional
	@Override
	public ResponseEntity<Map<String, Object>> agregarPedidos(List<CarritoItemDTO> carrito, int idUsuario) {
		Map<String, Object> respuesta = new HashMap<>();

		if (carrito == null || carrito.isEmpty()) {
			respuesta.put("mensaje", "Carrito vacío");
			return ResponseEntity.badRequest().body(respuesta);
		}

		Pedido pedido = new Pedido();
		pedido.setIdUsuario(idUsuario);
		pedido.setEstado("P");
		pedido.setFecha(LocalDateTime.now());
		pedido.setTotal(0);
		dao.save(pedido);

		List<DetallePedido> listaDetalles = new ArrayList<>();
		double totalGeneral = 0;
		double costoTotal = 0;

		for (CarritoItemDTO item : carrito) {

			Producto producto = productoDao.findById(item.getIdProducto())
					.orElseThrow(() -> new RuntimeException("Producto no encontrado"));

			// VALIDAR STOCK
			if (producto.getStock() < item.getCantidad()) {
				throw new RuntimeException("Stock insuficiente para el producto: " 
						+ producto.getNomProducto());
			}

			// OBTENER COSTO UNITARIO
			Double costoUnitario = obtenerUltimoCostoProducto(producto.getIdProducto());
			if (costoUnitario == null) {
				costoUnitario = 0.0;
			}

			// DESCONTAR STOCK
			producto.setStock(producto.getStock() - item.getCantidad());
			productoDao.save(producto);

			DetallePedido detalle = new DetallePedido();
			detalle.setIdPedido(pedido.getIdPedido());
			detalle.setIdProducto(item.getIdProducto());
			detalle.setCantidad(item.getCantidad());
			detalle.setPrecio(item.getPrecio());
			detalle.setCostoUnitario(costoUnitario);
			detalle.setSubtotal(item.getCantidad() * item.getPrecio());

			totalGeneral += detalle.getSubtotal();
			costoTotal += (detalle.getCantidad() * costoUnitario);
			listaDetalles.add(detalle);
		}

		detalleDao.saveAll(listaDetalles);

		pedido.setTotal(totalGeneral);
		dao.save(pedido);

		respuesta.put("mensaje", "Pedido registrado correctamente");
		respuesta.put("total", totalGeneral);
		respuesta.put("costoTotal", costoTotal);
		respuesta.put("ganancia", totalGeneral - costoTotal);
		respuesta.put("pedido", pedido);

		return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
	}
	
	// Método auxiliar en el Service
		private Double obtenerUltimoCostoProducto(Long idProducto) {
			String sql = "SELECT costo_unitario FROM detalle_orden_compra " +
			             "WHERE id_producto = ? ORDER BY id_detalle_compra DESC LIMIT 1";
			
			try {
				return jdbcTemplate.queryForObject(sql, Double.class, idProducto);
			} catch (Exception e) {
				return null;
			}
		}
	
	@Override
	public ResponseEntity<Map<String, Object>> obtenerPedidosUSP() {
		Map<String, Object> respuesta = new HashMap<>();
	    List<Object[]> result = dao.listarPedidosUSP();

	    if (result.isEmpty()) {
	        respuesta.put("mensaje", "No existen registros");
	        respuesta.put("status", HttpStatus.NOT_FOUND);
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
	    }

	    Map<Long, PedidoHistorialDTO> pedidosMap = new LinkedHashMap<>();

	    for (Object[] fila : result) {

	    	Long idPedido = ((Number) fila[0]).longValue();

	    	PedidoHistorialDTO pedido = pedidosMap.get(idPedido);

	    	if (pedido == null) {

	    	    pedido = new PedidoHistorialDTO();
	    	    pedido.setIdPedido(idPedido);

	    	    // fecha creación
	    	    Date date = (Date) fila[1];
	    	    LocalDateTime fecha = date.toInstant()
	    	            .atZone(ZoneId.systemDefault())
	    	            .toLocalDateTime();
	    	    pedido.setFecha(fecha);

	    	    // fecha_atendido
	    	    if (fila[2] != null) {
	    	        Date dateAtendido = (Date) fila[2];
	    	        LocalDateTime fechaAtendido = dateAtendido.toInstant()
	    	                .atZone(ZoneId.systemDefault())
	    	                .toLocalDateTime();
	    	        pedido.setFechaAtendido(fechaAtendido);
	    	    }

	    	    // fecha_enviado
	    	    if (fila[3] != null) {
	    	        Date dateEnviado = (Date) fila[3];
	    	        LocalDateTime fechaEnviado = dateEnviado.toInstant()
	    	                .atZone(ZoneId.systemDefault())
	    	                .toLocalDateTime();
	    	        pedido.setFechaEnviado(fechaEnviado);
	    	    }

	    	    pedido.setTotal(((Number) fila[4]).doubleValue());
	    	    pedido.setEstado(fila[5].toString());
	    	    pedido.setNumeroComprobante((String) fila[6]);
	    	    pedido.setNombreCliente((String) fila[7]);
	    	    pedido.setCorreoCliente((String) fila[8]);

	    	    pedido.setDetalles(new ArrayList<>());

	    	    pedidosMap.put(idPedido, pedido);
	    	}

	    	// detalles
	    	DetallePedidoUsuarioDTO detalle = new DetallePedidoUsuarioDTO();
	    	detalle.setNomProducto((String) fila[10]);
	    	detalle.setNomCategoria((String) fila[11]);
	    	detalle.setCantidad(((Number) fila[12]).intValue());
	    	detalle.setPrecio(((Number) fila[13]).doubleValue());
	    	detalle.setSubtotal(((Number) fila[14]).doubleValue());

	    	pedido.getDetalles().add(detalle);
	    }

	    respuesta.put("mensaje", "Lista de pedidos");
	    respuesta.put("status", HttpStatus.OK);
	    respuesta.put("datos", new ArrayList<>(pedidosMap.values()));

	    return ResponseEntity.ok(respuesta);
	}

	@Override
	public ResponseEntity<Map<String, Object>> actualizaPedidoEstado(Pedido pedido, Long id) {
		Map<String, Object> respuesta = new HashMap<>();
	    Optional<Pedido> pedidoExistente = dao.findById(id);

	    if (pedidoExistente.isEmpty()) {
	        respuesta.put("mensaje", "Pedido no encontrado");
	        respuesta.put("status", HttpStatus.NOT_FOUND);
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
	    }

	    Pedido p = pedidoExistente.get();

	    String estadoActual = p.getEstado();
	    String nuevoEstado = pedido.getEstado();

	    // P → A
	    if ("P".equals(estadoActual) && "A".equals(nuevoEstado)) {
	        p.setEstado("A");
	        p.setFechaAtendido(LocalDateTime.now());
	    }

	    // A → E
	    else if ("A".equals(estadoActual) && "E".equals(nuevoEstado)) {
	        p.setEstado("E");
	        p.setFechaEnviado(LocalDateTime.now());
	    }

	    else {
	        respuesta.put("mensaje", "Transición de estado no permitida");
	        respuesta.put("status", HttpStatus.BAD_REQUEST);
	        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
	    }

	    dao.save(p);

	    respuesta.put("mensaje", "Estado actualizado correctamente");
	    respuesta.put("status", HttpStatus.OK);
	    respuesta.put("pedido", p);

	    return ResponseEntity.ok(respuesta);
	}

	@Override
	public ResponseEntity<Map<String, Object>> obtenerHistorialPedidosUsuarioUSP(Long id) {

	    Map<String, Object> respuesta = new HashMap<>();
	    List<Object[]> result = dao.listarHistorialPedidosUsuarioUSP(id);

	    if (result.isEmpty()) {
	        respuesta.put("mensaje", "No existen registros");
	        respuesta.put("status", HttpStatus.NOT_FOUND);
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
	    }

	    Map<Long, PedidoHistorialDTO> pedidosMap = new LinkedHashMap<>();

	    for (Object[] fila : result) {

	    	Long idPedido = ((Number) fila[0]).longValue();

	    	PedidoHistorialDTO pedido = pedidosMap.get(idPedido);

	    	if (pedido == null) {

	    	    pedido = new PedidoHistorialDTO();
	    	    pedido.setIdPedido(idPedido);

	    	    // fecha creación
	    	    Date date = (Date) fila[1];
	    	    LocalDateTime fecha = date.toInstant()
	    	            .atZone(ZoneId.systemDefault())
	    	            .toLocalDateTime();
	    	    pedido.setFecha(fecha);

	    	    // fecha_atendido
	    	    if (fila[2] != null) {
	    	        Date dateAtendido = (Date) fila[2];
	    	        LocalDateTime fechaAtendido = dateAtendido.toInstant()
	    	                .atZone(ZoneId.systemDefault())
	    	                .toLocalDateTime();
	    	        pedido.setFechaAtendido(fechaAtendido);
	    	    }

	    	    // fecha_enviado
	    	    if (fila[3] != null) {
	    	        Date dateEnviado = (Date) fila[3];
	    	        LocalDateTime fechaEnviado = dateEnviado.toInstant()
	    	                .atZone(ZoneId.systemDefault())
	    	                .toLocalDateTime();
	    	        pedido.setFechaEnviado(fechaEnviado);
	    	    }

	    	    pedido.setTotal(((Number) fila[4]).doubleValue());

	    	    // ✅ estado ahora es índice 5
	    	    pedido.setEstado(fila[5].toString());
	    	    
	    	    pedido.setNumeroComprobante((String) fila[6]);
	    	    
	    	    
	    	    
	    	    if (fila[7] != null) {
	    	    	pedido.setMetodo(fila[7].toString());
	    	    }
	    	    
	    	    

	    	    pedido.setDetalles(new ArrayList<>());

	    	    pedidosMap.put(idPedido, pedido);
	    	}

	    	// detalles
	    	DetallePedidoUsuarioDTO detalle = new DetallePedidoUsuarioDTO();
	    	detalle.setNomProducto((String) fila[9]);
	    	detalle.setNomCategoria((String) fila[10]);
	    	detalle.setCantidad(((Number) fila[11]).intValue());
	    	detalle.setPrecio(((Number) fila[12]).doubleValue());
	    	detalle.setSubtotal(((Number) fila[13]).doubleValue());

	        pedido.getDetalles().add(detalle);
	    }

	    respuesta.put("mensaje", "Lista de pedidos");
	    respuesta.put("status", HttpStatus.OK);
	    respuesta.put("datos", new ArrayList<>(pedidosMap.values()));

	    return ResponseEntity.ok(respuesta);
	}

	@Override
	public ResponseEntity<Map<String, Object>> obtenerComprobante(Long idPedido) {
		Map<String, Object> response = new HashMap<>();

	    List<Object[]> data = dao.obtenerComprobante(idPedido);

	    response.put("data", data);
	    return ResponseEntity.ok(response);
	}

	

	

}
