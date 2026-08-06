package com.app.services;

import java.util.Map;

import org.springframework.http.ResponseEntity;

import com.app.models.OrdenCompraDTO;

public interface OrdenCompraService {
	public ResponseEntity<Map<String, Object>> registrarOrdenCompra(OrdenCompraDTO ordenCompraDTO);
}
