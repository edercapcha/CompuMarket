package com.app.services;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;

import com.app.models.Usuario;

public interface UsuarioService {
	
		
	public ResponseEntity<Map<String, Object>> registrarUsuario(Usuario usuario);
	
	public List<Usuario> listarUsuarios();

	public ResponseEntity<Map<String, Object>> crearUsuario(Usuario usuario);

	public ResponseEntity<Map<String, Object>> actualizarUsuario(Long id, Usuario usuario);

	public ResponseEntity<Map<String, Object>> eliminarUsuario(Long id);

}
