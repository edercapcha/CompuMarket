package com.app.services;

import java.util.Map;

import org.springframework.http.ResponseEntity;

import com.app.models.Categoria;


public interface CategoriaService {
	public ResponseEntity<Map<String, Object>> listaCategorias();
	public ResponseEntity<Map<String, Object>> listaCategoriaPorId(Long id);
	public ResponseEntity<Map<String, Object>> agregaCategoria(Categoria categoria);
	public ResponseEntity<Map<String, Object>> actualizaCategoria(Categoria categoria, Long id);
	public ResponseEntity<Map<String, Object>> eliminarCategoria(Long id);
	

}
