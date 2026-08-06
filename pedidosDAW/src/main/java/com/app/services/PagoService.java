package com.app.services;

import java.util.Map;

import org.springframework.http.ResponseEntity;

public interface PagoService {
	
	public ResponseEntity<Map<String, Object>> registrarPago(Long idPedido, String metodo);
	
}
