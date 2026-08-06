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

import com.app.models.Marca;
import com.app.repository.MarcaRepository;
import com.app.services.MarcaService;

@Service
public class MarcaServiceImpl implements MarcaService{
	
	@Autowired
    private MarcaRepository dao;

	@Override
	public ResponseEntity<Map<String, Object>> listaMarcas() {
		        
        Map<String, Object> respuesta = new HashMap<>();
		List<Marca> marcas = dao.findAll();
		
		if( !marcas.isEmpty() ) {
			respuesta.put("mensaje", "Lista de marcas");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("marcas", marcas);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "No existen registros");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}

	@Override
	public ResponseEntity<Map<String, Object>> listaMarcaPorId(Long id) {
		Map<String, Object> respuesta = new HashMap<>();
		Optional<Marca> marcas = dao.findById(id);

		if( !marcas.isEmpty() ) {
			respuesta.put("mensaje", "Lista de marcas por Id");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("marcas", marcas);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "No existen registros para el Id: " + id);
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}

	@Override
	public ResponseEntity<Map<String, Object>> agregaMarca(Marca marca) {
		        
        Map<String, Object> respuesta = new HashMap<>();
		dao.save(marca);
		respuesta.put("mensaje", "Se añadió correctamente la marca");
		respuesta.put("fecha", new Date());
		respuesta.put("status", HttpStatus.CREATED);
		respuesta.put("marcas", marca);
		return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
	}

	@Override
	public ResponseEntity<Map<String, Object>> actualizaMarca(Marca marca, Long id) {
		Map<String, Object> respuesta = new HashMap<>();
		Optional<Marca> marcaExistente = dao.findById(id);
		
		if( !marcaExistente.isEmpty() ) {
			Marca m = marcaExistente.get();
			m.setNomMarca(marca.getNomMarca());
			dao.save(m);
			
			respuesta.put("mensaje", "Se actualizó correctamente la marca");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("marcas", m);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "Error en la actualización de la marca");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}

	@Override
	public ResponseEntity<Map<String, Object>> eliminarMarca(Long id) {
		Map<String, Object> respuesta = new HashMap<>();
		Optional<Marca> marcaExistente = dao.findById(id);
		
		if( !marcaExistente.isEmpty() ) {
			Marca m = marcaExistente.get();
			dao.delete(m);
			
			respuesta.put("mensaje", "Se eliminó a la marca con id: " + id);
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "Marca no encontrado con el id: " + id);
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}

}
