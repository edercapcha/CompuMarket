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

import com.app.models.Marca;
import com.app.services.MarcaService;

@RestController
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201"}) //para decirle que voy a trabajar en angular
@RequestMapping("/api/marcas")
public class MarcaController {
	
	@Autowired
    private MarcaService service;

    @GetMapping
    public ResponseEntity<Map<String, Object>> lista(){
        return service.listaMarcas();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> listaPorId(@PathVariable Long id){
        return service.listaMarcaPorId(id);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> agrega(@RequestBody Marca marca){
        return service.agregaMarca(marca);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualiza(@RequestBody Marca marca,@PathVariable Long id){
        return service.actualizaMarca(marca,id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Long id){
        return service.eliminarMarca(id);
    }
	
}
