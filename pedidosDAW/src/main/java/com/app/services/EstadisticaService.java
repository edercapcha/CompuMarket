package com.app.services;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;

public interface EstadisticaService {
	
	public ResponseEntity<Map<String, Object>> obtenerTop10ProductosMasVendidosUSP();
	public ResponseEntity<Map<String, Object>> obtenerTop10CategoriasMasVendidasUSP();
	public ResponseEntity<Map<String, Object>> obtenerPorcentajeVentaPorCategoriaUSP();
	public ResponseEntity<Map<String, Object>> obtenerTotalPedidos();
	
	
	public ResponseEntity<Map<String, Object>> obtenerTop10ProductosMasVendidosMesAnioUSP(int mes, int anio);
	
	public ResponseEntity<Map<String, Object>> obtenerTop10CategoriasMasVendidasMesAnioUSP(int mes, int anio);
	
	public ResponseEntity<Map<String, Object>> obtenerPorcentajeVentaPorCategoriaMesAnioUSP(int mes, int anio);
	
	public ResponseEntity<Map<String, Object>> obtenerTop10UsuariosCompradores(int mes, int anio);
	
	public ResponseEntity<Map<String, Object>> obtenerTotalPedidosMesAnio(int mes, int anio);
	
	public ResponseEntity<Map<String, Object>> listarAniosDisponibles();
	
	public ResponseEntity<Map<String, Object>> listarMesesPorAnio(int anio);
	
	/******/
	
	public ResponseEntity<Map<String, Object>> obtenerTotalCosto();
	public ResponseEntity<Map<String, Object>> obtenerTotalCostoMesAnio(int mes, int anio);
	public ResponseEntity<Map<String, Object>> obtenerGanancia();
	public ResponseEntity<Map<String, Object>> obtenerGananciaMesAnio(int mes, int anio);
}
