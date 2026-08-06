package com.app.services;

import java.util.Map;

import org.springframework.http.ResponseEntity;

import com.app.models.ProductoIARequest;

public interface IAService {
	/*
	String generarDescripcionProducto(ProductoIARequest request);
	String generarDescripcionProductoOpenAI(ProductoIARequest request);
	*/
	
	ResponseEntity<Map<String, Object>> generarDescripcionProducto(ProductoIARequest request);

	ResponseEntity<Map<String, Object>> generarDescripcionProductoOpenAI(ProductoIARequest request);
	
	ResponseEntity<Map<String, Object>> listarProductosSinVentas();
	ResponseEntity<Map<String, Object>> listarProductosBajoStock();
	ResponseEntity<Map<String, Object>> listarProductosBajaRotacion();
	
	ResponseEntity<Map<String, Object>> obtenerResumenIA();
	
	ResponseEntity<Map<String, Object>> generarAnalisisIA(); //llama3.2
	
	ResponseEntity<Map<String, Object>> generarAnalisisOpenAI(); //OpenAI
	
	ResponseEntity<Map<String, Object>> generarDiagnosticoEstrategico(); //OpenAI2
	
	
	
	
}
