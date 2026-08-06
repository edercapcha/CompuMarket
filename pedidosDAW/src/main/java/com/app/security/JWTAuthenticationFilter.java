package com.app.security;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.app.models.Auth;
import com.app.servicesImpl.UserDetailImplement;
import com.app.util.Token;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JWTAuthenticationFilter extends UsernamePasswordAuthenticationFilter{

	@Override
	public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
			throws AuthenticationException {

		Auth authCredenciales = new Auth();
		
		try {
			authCredenciales = new ObjectMapper().readValue(request.getReader(), Auth.class);
		} catch (Exception e) {
		}
		
		UsernamePasswordAuthenticationToken userPAT = new UsernamePasswordAuthenticationToken(
				authCredenciales.getEmail(),
				authCredenciales.getPassword(),
				Collections.emptyList()
				);
		
		return getAuthenticationManager().authenticate(userPAT);
	}
	
	@Override
	protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain,
			Authentication authResult) throws IOException, ServletException {

		UserDetailImplement userDetails = (UserDetailImplement) authResult.getPrincipal();
		String token = Token.crearToken(userDetails.getUser(), userDetails.getUsername());
		
		// Agrega el token al header Authorization
		response.addHeader("Authorization", "Bearer "+ token);
		/*
		response.getWriter().flush();
		
		super.successfulAuthentication(request, response, chain, authResult);
		*/
		
		// Crea un mapa para enviar tanto el token como los datos del usuario
	    Map<String, Object> responseBody = new HashMap<>();
	    responseBody.put("token", token);
	    responseBody.put("usuario", Map.of(
	            "id", userDetails.getUsuario().getId(),
	            "nombre", userDetails.getUser(),
	            
	            "email", userDetails.getUsername(),  // Suponiendo que el username es el email
	            //"rol", userDetails.getRol()
	            "rol", userDetails.getUsuario().getId_rol()
	            //"apellido", userDetails.getUsuario().getApellido()
	        ));

	    // Convierte el mapa a JSON y envíalo en la respuesta
	    response.setContentType("application/json");
	    response.getWriter().write(new ObjectMapper().writeValueAsString(responseBody));

	    response.getWriter().flush();
	}
	
	
	
}
