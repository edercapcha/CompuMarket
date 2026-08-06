package com.app.services;

import java.util.Map;

import org.springframework.http.ResponseEntity;

import com.app.models.Marca;

public interface MarcaService {
	
	public ResponseEntity<Map<String, Object>> listaMarcas();
    public ResponseEntity<Map<String, Object>> listaMarcaPorId(Long id);
    public ResponseEntity<Map<String, Object>> agregaMarca(Marca marca);
    public ResponseEntity<Map<String, Object>> actualizaMarca(Marca marca, Long id);
    public ResponseEntity<Map<String, Object>> eliminarMarca(Long id);
	
}
