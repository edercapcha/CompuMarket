package com.app.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.app.services.PagoService;

@RestController
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201"})
@RequestMapping("/api/pagos")
public class PagoController {
	
	@Autowired
    private PagoService service;

    @PostMapping
    public ResponseEntity<Map<String, Object>> registrarPago(
            @RequestParam Long idPedido,
            @RequestParam String metodo) {

        return service.registrarPago(idPedido, metodo);
    }
	
}
