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

import com.app.models.Categoria;

import com.app.repository.CategoriaRepository;

import com.app.services.CategoriaService;

@Service
public class CategoriaServiceImpl implements CategoriaService {
	@Autowired
	private CategoriaRepository dao;
	
	@Override
	public ResponseEntity<Map<String, Object>> listaCategorias() {
		
		Map<String, Object> respuesta = new HashMap<>();
		List<Categoria> categorias = dao.findAll();
		
		if( !categorias.isEmpty() ) {
			respuesta.put("mensaje", "Lista de categorias");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("categorias", categorias);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "No existen registros");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}
	
	@Override
	public ResponseEntity<Map<String, Object>> listaCategoriaPorId(Long id) {
		Map<String, Object> respuesta = new HashMap<>();
		Optional<Categoria> categorias = dao.findById(id);

		if( !categorias.isEmpty() ) {
			respuesta.put("mensaje", "Lista de categorías por Id");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("categorias", categorias);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "No existen registros para el Id: " + id);
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}

	@Override
	public ResponseEntity<Map<String, Object>> agregaCategoria(Categoria categoria) {
		Map<String, Object> respuesta = new HashMap<>();
		dao.save(categoria);
		respuesta.put("mensaje", "Se añadió correctamente la categoría");
		respuesta.put("fecha", new Date());
		respuesta.put("status", HttpStatus.CREATED);
		respuesta.put("categorias", categoria);
		return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
	}
	
	@Override
	public ResponseEntity<Map<String, Object>> actualizaCategoria(Categoria categoria, Long id) {
		Map<String, Object> respuesta = new HashMap<>();
		Optional<Categoria> categoriaExistente = dao.findById(id);
		
		if( !categoriaExistente.isEmpty() ) {
			Categoria c = categoriaExistente.get();
			c.setNomCategoria(categoria.getNomCategoria());
			c.setDescripcion(categoria.getDescripcion());			
			dao.save(c);
			
			respuesta.put("mensaje", "Se actualizó correctamente la categoria");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("categorias", c);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "Error en la actualización de la categoria");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}

	@Override
	public ResponseEntity<Map<String, Object>> eliminarCategoria(Long id) {
		Map<String, Object> respuesta = new HashMap<>();
		Optional<Categoria> categoriaExistente = dao.findById(id);
		
		if( !categoriaExistente.isEmpty() ) {
			Categoria c = categoriaExistente.get();
			dao.delete(c);
			
			respuesta.put("mensaje", "Se eliminó a la categoria con id: " + id);
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "Categoria no encontrado con el id: " + id);
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}
	
	
	
	

	
}
