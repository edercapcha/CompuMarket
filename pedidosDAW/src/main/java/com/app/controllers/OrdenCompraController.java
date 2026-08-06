package com.app.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.models.OrdenCompraDTO;
import com.app.services.OrdenCompraService;

import org.springframework.web.bind.annotation.RequestBody;

@RestController
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201"})
@RequestMapping("/api/ordenes-compra")
public class OrdenCompraController {
	
	@Autowired
	private OrdenCompraService ordenCompraService;
	
	@PostMapping
	public ResponseEntity<Map<String, Object>> registrarOrdenCompra(@RequestBody OrdenCompraDTO ordenCompraDTO) {
		return ordenCompraService.registrarOrdenCompra(ordenCompraDTO);
	}

}
