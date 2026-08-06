package com.app.servicesImpl;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.app.models.Producto;
import com.app.models.ProductoDTO;
import com.app.repository.ProductoRepository;
import com.app.services.ProductoService;

@Service
public class ProductoServiceImpl implements ProductoService{
	
	@Autowired
	private ProductoRepository dao;
	
	@Override
	public ResponseEntity<Map<String, Object>> listaProductos() {
		Map<String, Object> respuesta = new HashMap<>();
		List<Producto> productos = dao.findAll();
		
		if( !productos.isEmpty() ) {
			respuesta.put("mensaje", "Lista de productos");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("productos", productos);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "No existen registros");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}

	@Override
	public ResponseEntity<Map<String, Object>> obtenerProductosUSP() {
		Map<String, Object> respuesta = new HashMap<>();
		
		
		
		List<Object[]> result = dao.listarProductosUSP();
		
		if(!result.isEmpty() ) {
			
			List<ProductoDTO> listaProductoDTO = new ArrayList<>();
			
			for (Object[] fila : result) {
				ProductoDTO productoDTO = new ProductoDTO();
				productoDTO.setIdProducto((Long) fila[0]);
				productoDTO.setNomProducto((String) fila[1]);
				productoDTO.setPrecio((Double) fila[2]);
				productoDTO.setDescripcion((String) fila[3]);
				productoDTO.setRutaImagen((String) fila[4]);
				productoDTO.setStock((Integer) fila[5]);
				productoDTO.setIdCategoria((Long) fila[6]);
				productoDTO.setNomCategoria((String) fila[7]);
				productoDTO.setIdMarca((Long) fila[8]);
				productoDTO.setNomMarca((String) fila[9]);
				productoDTO.setIdProveedor((Long) fila[10]);
				productoDTO.setNomProveedor((String) fila[11]);
				
	        	
				listaProductoDTO.add(productoDTO);
				//System.out.println("Número de productos: " + listaProductoDTO.size());
	        }
			
			
			respuesta.put("mensaje", "Lista de productos");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("productos", listaProductoDTO);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "No existen registros");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
		
	}

	@Override
	public ResponseEntity<Map<String, Object>> listarProductosPorId(Long id) {
		Map<String, Object> respuesta = new HashMap<>();
		Optional<Producto> producto = dao.findById(id);
		//List<Object[]> producto = dao.listarProductoPorIdUSP(id);
		
	    //Optional<Object[]> producto = dao.listarProductoPorIdUSP(id).stream().findFirst();		

		if( !producto.isEmpty() ) {			
	        
			respuesta.put("mensaje", "Lista de productos por Id");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("productos", producto);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "No existen productos para el Id: " + id);
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}

	@Override
	public ResponseEntity<Map<String, Object>> agregaProducto(Producto producto) {
		Map<String, Object> respuesta = new HashMap<>();
		dao.save(producto);
		respuesta.put("mensaje", "Se añadió correctamente al producto");
		respuesta.put("fecha", new Date());
		respuesta.put("status", HttpStatus.CREATED);
		respuesta.put("productos", producto);
		return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
	}

	@Override
	public ResponseEntity<Map<String, Object>> actualizaProducto(Producto producto, Long id) {
		Map<String, Object> respuesta = new HashMap<>();
		Optional<Producto> productoExistente = dao.findById(id);
		
		if( !productoExistente.isEmpty() ) {
			Producto p = productoExistente.get();
			p.setNomProducto(producto.getNomProducto());
			p.setIdMarca(producto.getIdMarca());
			p.setDescripcion(producto.getDescripcion());
			p.setPrecio(producto.getPrecio());
			p.setRutaImagen(producto.getRutaImagen());
			p.setIdCategoria(producto.getIdCategoria());	
			p.setStock(producto.getStock());
			dao.save(p);
			
			respuesta.put("mensaje", "Se actualizó correctamente el producto");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("Productos", p);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "Error en la actualización del producto");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}

	@Override
	public ResponseEntity<Map<String, Object>> eliminarProducto(Long id) {
		Map<String, Object> respuesta = new HashMap<>();
		Optional<Producto> productoExistente = dao.findById(id);
		
		if( !productoExistente.isEmpty() ) {
			Producto p = productoExistente.get();
			dao.delete(p);
			
			respuesta.put("mensaje", "Se eliminó al producto con id: " + id);
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "Producto no encontrado con el id: " + id);
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}

	@Override
	public ResponseEntity<Map<String, Object>> obtenerContador(Long id) {
		Map<String, Object> respuesta = new HashMap<>();
		Long conta = dao.contarProductosPorCategoria(id);
		if( conta != null && conta > 0 ) {
			respuesta.put("mensaje", "Contador");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("contador", conta);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else if (conta == 0) {
			respuesta.put("mensaje", "Contador");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("contador", 0);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);	
		}else {
			respuesta.put("mensaje", "No existen registros");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}
	
	@Override
	public ResponseEntity<Map<String, Object>> obtenerContadorMarca(Long id) {
		Map<String, Object> respuesta = new HashMap<>();
		Long conta = dao.contarProductosPorMarca(id);
		if( conta != null && conta > 0 ) {
			respuesta.put("mensaje", "Contador");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("contador", conta);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else if (conta == 0) {
			respuesta.put("mensaje", "Contador");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("contador", 0);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);	
		}else {
			respuesta.put("mensaje", "No existen registros");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}
	
	@Override
	public ResponseEntity<Map<String, Object>> obtenerContadorProveedor(Long id) {
		Map<String, Object> respuesta = new HashMap<>();
		Long conta = dao.contarProductosPorProveedor(id);
		if( conta != null && conta > 0 ) {
			respuesta.put("mensaje", "Contador");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("contador", conta);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else if (conta == 0) {
			respuesta.put("mensaje", "Contador");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("contador", 0);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);	
		}else {
			respuesta.put("mensaje", "No existen registros");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}

	@Override
	public ResponseEntity<Map<String, Object>> obtenerProductosPorIdCategoria(Integer id) {
		Map<String, Object> respuesta = new HashMap<>();
		List<Producto> producto = dao.findAllByIdCategoria(id);
		//List<Object[]> producto = dao.listarProductoPorIdUSP(id);
		
	    //Optional<Object[]> producto = dao.listarProductoPorIdUSP(id).stream().findFirst();		

		if( !producto.isEmpty() ) {
			respuesta.put("mensaje", "Lista de productos");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("productos", producto);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "No existen registros");
			respuesta.put("fecha", new Date());
			//respuesta.put("productos", producto);
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}

	

	
}
