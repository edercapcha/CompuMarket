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

import com.app.models.Producto;
import com.app.services.ProductoService;

@RestController
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201"}) //para decirle que voy a trabajar en angular
@RequestMapping("/api/productos")
public class ProductoController {
	
	@Autowired
	private ProductoService service;
	
	@GetMapping
	public ResponseEntity<Map<String, Object>> listar(){
		return service.listaProductos();
	}
	
	@GetMapping("/usp")
    public ResponseEntity<Map<String, Object>> listarUSP() {
        return service.obtenerProductosUSP();
    }
	
	@GetMapping("/{id}")
	public ResponseEntity<Map<String, Object>> listarPorID(@PathVariable Long id){
		return service.listarProductosPorId(id);
	}
	
	@PostMapping
	public ResponseEntity<Map<String, Object>> agregar(@RequestBody Producto producto) {
		return service.agregaProducto(producto);
	}
	
	@PutMapping ("/{id}")
	public ResponseEntity<Map<String, Object>> editar(@RequestBody Producto producto, @PathVariable Long id){
		return service.actualizaProducto(producto, id);
	}
	
	@DeleteMapping ("/{id}")
	public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id) {
		return service.eliminarProducto(id);
	}
	
	@GetMapping ("/count/{id}")
	public ResponseEntity<Map<String, Object>> contarProdCat(@PathVariable Long id){
		return service.obtenerContador(id);
	}
	
	@GetMapping ("/countMarca/{id}")
	public ResponseEntity<Map<String, Object>> contarProdMarca(@PathVariable Long id){
		return service.obtenerContadorMarca(id);
	}
	
	@GetMapping ("/countProveedor/{id}")
	public ResponseEntity<Map<String, Object>> contarProdProveedor(@PathVariable Long id){
		return service.obtenerContadorProveedor(id);
	}
	
	@GetMapping("/categoria/{id}")
	public ResponseEntity<Map<String, Object>> listarProductoPorIdCategoria(@PathVariable Integer id){
		return service.obtenerProductosPorIdCategoria(id);
	}
	
}
