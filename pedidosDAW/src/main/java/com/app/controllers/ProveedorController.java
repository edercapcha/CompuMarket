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

import com.app.models.Proveedor;
import com.app.services.ProveedorService;

@RestController
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201"}) //para decirle que voy a trabajar en angular
@RequestMapping("/api/proveedores")
public class ProveedorController {
	
	@Autowired
    private ProveedorService service;

    @GetMapping
    public ResponseEntity<Map<String, Object>> lista(){
        return service.listaProveedores();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> listaPorId(@PathVariable Long id){
        return service.listaProveedorPorId(id);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> agrega(@RequestBody Proveedor proveedor){
        return service.agregaProveedor(proveedor);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualiza(@RequestBody Proveedor proveedor,@PathVariable Long id){
        return service.actualizaProveedor(proveedor,id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id){
        return service.eliminarProveedor(id);
    }

}
