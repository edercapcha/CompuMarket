package com.app.servicesImpl;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.app.models.Proveedor;
import com.app.repository.ProveedorRepository;
import com.app.services.ProveedorService;

@Service
public class ProveedorServiceImpl implements ProveedorService{
	
	@Autowired
	private ProveedorRepository dao;
	
	@Override
	public ResponseEntity<Map<String, Object>> listaProveedores() {
		Map<String, Object> respuesta = new HashMap<>();
		List<Proveedor> proveedores = dao.findAll();
		
		if( !proveedores.isEmpty() ) {
			respuesta.put("mensaje", "Lista de proveedores");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("proveedores", proveedores);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "No existen registros");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}

	@Override
	public ResponseEntity<Map<String, Object>> listaProveedorPorId(Long id) {
		Map<String, Object> respuesta = new HashMap<>();
		Optional<Proveedor> proveedores = dao.findById(id);

		if( !proveedores.isEmpty() ) {
			respuesta.put("mensaje", "Lista de proveedores por Id");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("proveedores", proveedores);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "No existen registros para el Id: " + id);
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}

	@Override
	public ResponseEntity<Map<String, Object>> agregaProveedor(Proveedor proveedor) {
		Map<String, Object> respuesta = new HashMap<>();
		dao.save(proveedor);
		respuesta.put("mensaje", "Se añadió correctamente el proveedor");
		respuesta.put("fecha", new Date());
		respuesta.put("status", HttpStatus.CREATED);
		respuesta.put("proveedores", proveedor);
		return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
	}

	@Override
	public ResponseEntity<Map<String, Object>> actualizaProveedor(Proveedor proveedor, Long id) {
		Map<String, Object> respuesta = new HashMap<>();
		Optional<Proveedor> proveedorExistente = dao.findById(id);
		
		if( !proveedorExistente.isEmpty() ) {
			Proveedor p = proveedorExistente.get();
			p.setNomProveedor(proveedor.getNomProveedor());
			p.setTelefono(proveedor.getTelefono());
			p.setCorreo(proveedor.getCorreo());
			p.setDireccion(proveedor.getDireccion());
			
			
			dao.save(p);
			
			respuesta.put("mensaje", "Se actualizó correctamente el proveedor");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("proveedores", p);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "Error en la actualización del proveedor");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}

	@Override
	public ResponseEntity<Map<String, Object>> eliminarProveedor(Long id) {
		Map<String, Object> respuesta = new HashMap<>();
		Optional<Proveedor> proveedorExistente = dao.findById(id);
		
		if( !proveedorExistente.isEmpty() ) {
			Proveedor p = proveedorExistente.get();
			dao.delete(p);
			
			respuesta.put("mensaje", "Se eliminó al proveedor con id: " + id);
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "Proveedor no encontrado con el id: " + id);
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}

}
