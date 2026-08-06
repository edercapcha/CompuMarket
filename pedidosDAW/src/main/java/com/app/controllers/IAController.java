package com.app.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.models.ProductoIARequest;
import com.app.services.IAService;

@RestController
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201"})
@RequestMapping("/api/inteligencia")
public class IAController {
	
	@Autowired
    private IAService service;
	
	// =========================
    // DESCRIPCIÓN PRODUCTO OLLAMA
    // =========================
	
	@PostMapping("/generar-descripcion")
	public ResponseEntity<Map<String, Object>> generarDescripcion(@RequestBody ProductoIARequest request) {

	    return service.generarDescripcionProducto(request);
	}
	
	// =========================
    // DESCRIPCIÓN PRODUCTO OPENAI
    // =========================
	
	@PostMapping("/generar-descripcionOpenAI")
	public ResponseEntity<Map<String, Object>> descripcionOpenAI(
	        @RequestBody ProductoIARequest request) {

	    return service.generarDescripcionProductoOpenAI(request);
	}
	
	// =========================
    // DATA PRODUCTS
    // =========================
	
    @GetMapping("/productos-sin-ventas")
    public ResponseEntity<Map<String, Object>> listarProductosSinVentas(){
        return service.listarProductosSinVentas();
    }
    
    @GetMapping("/productos-bajo-stock")
    public ResponseEntity<Map<String, Object>> listarProductosBajoStock(){
        return service.listarProductosBajoStock();
    }
    
    @GetMapping("/productos-baja-rotacion")
    public ResponseEntity<Map<String, Object>> listarProductosBajaRotacion(){
        return service.listarProductosBajaRotacion();
    }
    
    // =========================
    // RESUMEN GENERAL
    // =========================
    
    @GetMapping("/resumen")
    public ResponseEntity<Map<String, Object>> obtenerResumenIA(){
        return service.obtenerResumenIA();
    }
    
    // =========================
    // IA LOCAL (OLLAMA)
    // =========================
    
    @GetMapping("/analisis")
    public ResponseEntity<Map<String, Object>> generarAnalisisIA(){
        return service.generarAnalisisIA();
    }
    
    // =========================
    // IA CLOUD (OPENAI)
    // =========================
    
    @GetMapping("/analisis-openai")
    public ResponseEntity<Map<String, Object>> generarAnalisisOpenAI() {
        return service.generarAnalisisOpenAI();
    }
    
    @GetMapping("/analisis-openai2")
    public ResponseEntity<Map<String, Object>> generarDiagnosticoEstrategicoOpenAI() {
        return service.generarDiagnosticoEstrategico();
    }
    
    
    
    
	
}
