package com.app.servicesImpl;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.app.models.DetalleOrdenCompra;
import com.app.models.DetalleOrdenCompraDTO;
import com.app.models.OrdenCompra;
import com.app.models.OrdenCompraDTO;
import com.app.models.Producto;
import com.app.repository.DetalleOrdenCompraRepository;
import com.app.repository.OrdenCompraRepository;
import com.app.repository.ProductoRepository;
import com.app.services.OrdenCompraService;

import jakarta.transaction.Transactional;

@Service
public class OrdenCompraServiceImpl implements OrdenCompraService{
	
	@Autowired
	private OrdenCompraRepository ordenCompraDao;
	
	@Autowired
	private DetalleOrdenCompraRepository detalleOrdenCompraDao;
	
	@Autowired
	private ProductoRepository productoDao;
	
	@Override
	@Transactional
	public ResponseEntity<Map<String, Object>> registrarOrdenCompra(OrdenCompraDTO ordenCompraDTO) {
		
		System.out.println("=== DTO RECIBIDO ===");
	    System.out.println("Proveedor: " + ordenCompraDTO.getIdProveedor());
	    System.out.println("Detalles: " + ordenCompraDTO.getDetalles());
		
		Map<String, Object> respuesta = new HashMap<>();
		
		try {
			// Calcular total
			double total = 0;
			for (DetalleOrdenCompraDTO detalle : ordenCompraDTO.getDetalles()) {
				total += detalle.getCantidad() * detalle.getCostoUnitario();
			}
			
			// Crear orden de compra
			OrdenCompra ordenCompra = new OrdenCompra();
			ordenCompra.setIdProveedor(ordenCompraDTO.getIdProveedor());
			ordenCompra.setFecha(new Date());
			ordenCompra.setCondicionPago(ordenCompraDTO.getCondicionPago());
			ordenCompra.setMetodoPago(ordenCompraDTO.getMetodoPago());
			ordenCompra.setEstado("R"); // R = Registrada
			ordenCompra.setTotal(total);
			
			OrdenCompra ordenGuardada = ordenCompraDao.save(ordenCompra);
			
			// Crear detalles y actualizar stock
			for (DetalleOrdenCompraDTO detalleDTO : ordenCompraDTO.getDetalles()) {
				DetalleOrdenCompra detalle = new DetalleOrdenCompra();
				detalle.setIdOrdenCompra(ordenGuardada.getIdOrdenCompra());
				detalle.setIdProducto(detalleDTO.getIdProducto());
				detalle.setCantidad(detalleDTO.getCantidad());
				detalle.setCostoUnitario(detalleDTO.getCostoUnitario());
				detalle.setSubtotal(detalleDTO.getCantidad() * detalleDTO.getCostoUnitario());
				
				detalleOrdenCompraDao.save(detalle);
				
				// Actualizar stock del producto
				Producto producto = productoDao.findById(detalleDTO.getIdProducto()).orElse(null);
				if (producto != null) {
					producto.setStock(producto.getStock() + detalleDTO.getCantidad());
					productoDao.save(producto);
				}
			}
			
			respuesta.put("mensaje", "Orden de compra registrada correctamente");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.CREATED);
			respuesta.put("ordenCompra", ordenGuardada);
			return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
			
		} catch (Exception e) {
			respuesta.put("mensaje", "Error al registrar la orden de compra: " + e.getMessage());
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.INTERNAL_SERVER_ERROR);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
		}
	}
	
	
	
}
