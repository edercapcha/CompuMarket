package com.app.servicesImpl;

import java.util.Collection;
import java.util.Collections;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.app.models.Usuario;

import lombok.AllArgsConstructor;

//@AllArgsConstructor
public class UserDetailImplement implements UserDetails{ //es implementado por UserDetails

	private final Usuario usuario;
	
	public UserDetailImplement(Usuario usuario) {
	    this.usuario = usuario;
	}
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return Collections.emptyList();
	}

	@Override
	public String getPassword() {
		return usuario.getPassword();
	}

	@Override
	public String getUsername() {
		return usuario.getEmail();
	}
	
	//hasta aqui es la implementacion por default.. los demás lineas abajo se han agregado

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return true;
	}

	public String getUser() {
		return usuario.getNombre();
	}
	
	//agregado para cargar el rol
	public Integer getRol() {
		//return usuario.getRol();
		return usuario.getId_rol();
	}
	
		
	//agregado
	public Usuario getUsuario() {
	    return this.usuario;
	}
	
}
