package com.app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.app.models.Usuario;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long>{
	//traer un único registro
	Optional<Usuario> findOneByEmail(String email);
	
	List<Usuario> findByEstado(String estado);
}