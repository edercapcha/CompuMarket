package com.app.controllers;

import java.util.List;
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

import com.app.models.Usuario;
import com.app.services.UsuarioService;

@RestController
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201"}) //para decirle que voy a trabajar en angular
//@RequestMapping("/auth")
//@RequestMapping("/api/usuarios")
public class UsuarioController {
	
	@Autowired
	private UsuarioService service;
	
	/* Cliente */
	@PostMapping("/auth/register")
	public ResponseEntity<Map<String, Object>> registrarUsuario(@RequestBody Usuario usuario) {
		
		System.out.println("Datos recibidos del request: ");
        System.out.println("Nombre: " + usuario.getNombre());
        System.out.println("Apellido: " + usuario.getApellido());
        System.out.println("Email: " + usuario.getEmail());
        System.out.println("Password: " + usuario.getPassword());
        
		return service.registrarUsuario(usuario);
	}
	
	/* Usuarios internos*/
	@GetMapping("/api/usuarios")
	public List<Usuario> listarUsuarios() {
		return service.listarUsuarios();
	}
	
	@PostMapping("/api/usuarios")
	public ResponseEntity<Map<String, Object>> crearUsuario(@RequestBody Usuario usuario) {
		return service.crearUsuario(usuario);
	}
	
	@PutMapping("/api/usuarios/{id}")
	public ResponseEntity<Map<String, Object>> actualizarUsuario(
			@PathVariable Long id,
			@RequestBody Usuario usuario) {

		return service.actualizarUsuario(id, usuario);
	}
	
	@DeleteMapping("/api/usuarios/{id}")
	public ResponseEntity<Map<String, Object>> eliminarUsuario(@PathVariable Long id) {

		return service.eliminarUsuario(id);
	}
	
}
