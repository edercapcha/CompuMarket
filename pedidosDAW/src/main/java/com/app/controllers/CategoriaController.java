package com.app.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.models.Categoria;
import com.app.services.CategoriaService;



@RestController
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201"}) //para decirle que voy a trabajar en angular
@RequestMapping("/api/categorias")

public class CategoriaController {
	@Autowired
	private CategoriaService service;
	
	@GetMapping
	public ResponseEntity<Map<String, Object>> listar(){
		return service.listaCategorias();
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<Map<String, Object>> listarPorID(@PathVariable Long id){
		return service.listaCategoriaPorId(id);
	}
	
	@PostMapping
	public ResponseEntity<Map<String, Object>> agregar(@RequestBody Categoria categoria) {
		return service.agregaCategoria(categoria);
	}
	
	@PutMapping ("/{id}")
	public ResponseEntity<Map<String, Object>> editar(@RequestBody Categoria categoria, @PathVariable Long id){
		return service.actualizaCategoria(categoria, id);
	}
	
	@DeleteMapping ("/{id}")
	public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id) {
		return service.eliminarCategoria(id);
	}

}
