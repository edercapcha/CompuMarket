package com.app.services;


import java.util.Map;

import org.springframework.http.ResponseEntity;

import com.app.models.Producto;

//import org.springframework.http.ResponseEntity;

public interface ProductoService {

	public ResponseEntity<Map<String, Object>> listaProductos();
	
	public ResponseEntity<Map<String, Object>> obtenerProductosUSP();
	public ResponseEntity<Map<String, Object>> listarProductosPorId(Long id);
	public ResponseEntity<Map<String, Object>> agregaProducto(Producto producto);
	public ResponseEntity<Map<String, Object>> actualizaProducto(Producto producto, Long id);
	public ResponseEntity<Map<String, Object>> eliminarProducto(Long id);
	
	public ResponseEntity<Map<String, Object>> obtenerContador(Long id);
	public ResponseEntity<Map<String, Object>> obtenerContadorMarca(Long id);
	public ResponseEntity<Map<String, Object>> obtenerContadorProveedor(Long id);
	
	public ResponseEntity<Map<String, Object>> obtenerProductosPorIdCategoria(Integer id);
	
        
	
}
