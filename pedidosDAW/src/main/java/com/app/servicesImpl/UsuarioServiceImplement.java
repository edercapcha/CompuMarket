package com.app.servicesImpl;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.app.models.Usuario;
import com.app.repository.UsuarioRepository;
import com.app.services.UsuarioService;

@Service
public class UsuarioServiceImplement implements UsuarioService {
		
	@Autowired
    private UsuarioRepository dao;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
	public ResponseEntity<Map<String, Object>> registrarUsuario(Usuario usuario) {
    	
    	Map<String, Object> respuesta = new HashMap<>();
    	usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
    	usuario.setId_rol(3); // Cliente
    	usuario.setEstado("A"); //Activo
		dao.save(usuario);
		respuesta.put("mensaje", "Se añadió correctamente el usuario");
		respuesta.put("fecha", new Date());
		respuesta.put("status", HttpStatus.CREATED);
		respuesta.put("Usuario", usuario);
		return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
		
		
    	
		/*
    	// Encripta la contraseña antes de guardarla
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));

        // Guarda el usuario en la base de datos
        return usuarioRepository.save(usuario);
		*/
	}

	@Override
	public List<Usuario> listarUsuarios() {
		return dao.findByEstado("A");
	}

	@Override
	public ResponseEntity<Map<String, Object>> crearUsuario(Usuario usuario) {
		Map<String, Object> respuesta = new HashMap<>();

		usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
		usuario.setEstado("A");

		dao.save(usuario);

		respuesta.put("mensaje", "Usuario creado correctamente");
		respuesta.put("usuario", usuario);
		respuesta.put("status", HttpStatus.CREATED);

		return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
	}

	@Override
	public ResponseEntity<Map<String, Object>> actualizarUsuario(Long id, Usuario usuario) {
		Map<String, Object> respuesta = new HashMap<>();

		Usuario usuarioDB = dao.findById(id)
				.orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

		usuarioDB.setNombre(usuario.getNombre());
		usuarioDB.setApellido(usuario.getApellido());
		usuarioDB.setEmail(usuario.getEmail());
		usuarioDB.setId_rol(usuario.getId_rol());

		if(usuario.getPassword() != null && !usuario.getPassword().isEmpty()) {
			usuarioDB.setPassword(passwordEncoder.encode(usuario.getPassword()));
		}

		dao.save(usuarioDB);

		respuesta.put("mensaje", "Usuario actualizado correctamente");
		respuesta.put("usuario", usuarioDB);
		respuesta.put("status", HttpStatus.OK);

		return ResponseEntity.ok(respuesta);
	}

	@Override
	public ResponseEntity<Map<String, Object>> eliminarUsuario(Long id) {
		Map<String, Object> respuesta = new HashMap<>();

		Usuario usuarioDB = dao.findById(id)
				.orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

		usuarioDB.setEstado("I");

		dao.save(usuarioDB);

		respuesta.put("mensaje", "Usuario eliminado correctamente");
		respuesta.put("status", HttpStatus.OK);

		return ResponseEntity.ok(respuesta);
	}
	
}
