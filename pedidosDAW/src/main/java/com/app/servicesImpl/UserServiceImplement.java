package com.app.servicesImpl;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;

import com.app.models.Usuario;
import com.app.repository.UsuarioRepository;

@Service
public class UserServiceImplement implements UserDetailsService{ //se implementa de UserDetailsService

	@Autowired
	private UsuarioRepository dao;
	
	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		Usuario usuario = dao.findOneByEmail(email)
				.orElseThrow(() -> new UsernameNotFoundException("El usuario con dicho email: "+email+ "no existe."));
		
		//update fecha login
		//usuario.setFecha(new Date());
		dao.save(usuario);
			
		return new UserDetailImplement(usuario);
	}
		
}