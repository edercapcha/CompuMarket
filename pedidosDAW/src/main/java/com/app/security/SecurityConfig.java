package com.app.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;





@Configuration(proxyBeanMethods = false)
public class SecurityConfig {

	private final UserDetailsService userDetailsService;
	private final JWTAuthorizationFilter jwtAuthorizationFilter;
	  
	public SecurityConfig(JWTAuthorizationFilter jwtAuthorizationFilter,
              UserDetailsService userDetailsService) {
		  		this.jwtAuthorizationFilter = jwtAuthorizationFilter;
		  		this.userDetailsService = userDetailsService;
	  }
	
	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationManager authManager) throws Exception {
		
		JWTAuthenticationFilter jwtAuthenticationFilter = new JWTAuthenticationFilter();
		jwtAuthenticationFilter.setAuthenticationManager(authManager);
		jwtAuthenticationFilter.setFilterProcessesUrl("/login");
		
		return http
				.cors()
				.and()
				.csrf().disable()
				.authorizeHttpRequests()
				.requestMatchers("/auth/register").permitAll()  // Permite el acceso sin autenticación
				.requestMatchers("/api/productos/**").permitAll()
				.requestMatchers("/api/ordenes-compra/**").permitAll()
				.requestMatchers("/api/categorias/**").authenticated()
				.requestMatchers("/api/marcas/**").authenticated()
				.requestMatchers("/api/proveedores/**").permitAll()
				.requestMatchers("/api/estadisticas/**").permitAll()
				.requestMatchers("/api/pedidos/**").authenticated()
				.requestMatchers("/api/producto-ia/**").permitAll()
				.requestMatchers("/api/inteligencia/**").permitAll()
				.requestMatchers("/api/pagos/**").authenticated()
				.requestMatchers("/api/usuarios/**").permitAll()
				.requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
				.anyRequest().authenticated() //encargado de autentificar
				/*.and()
	            .httpBasic()*/
				.and()
				.sessionManagement()
				.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
				.and()
				.addFilter(jwtAuthenticationFilter)
				.addFilterBefore(jwtAuthorizationFilter, UsernamePasswordAuthenticationFilter.class)
				.build();
	}
	
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	/*
	autenticación básica:
	@Bean
	UserDetailsService userDetailsService() {
		InMemoryUserDetailsManager memoryManager = new InMemoryUserDetailsManager();
		memoryManager.createUser(
				User
				.withUsername("javier")
				.password(passwordEncoder().encode("password"))
				.roles()
				.build());
		return memoryManager;
	}
	*/
	
	@Bean
	AuthenticationManager authManager(HttpSecurity http) throws Exception {
		return http.getSharedObject(AuthenticationManagerBuilder.class)
				.userDetailsService(userDetailsService)
				.passwordEncoder(passwordEncoder())
				.and()
				.build();
			
	}
	
	//METODO PARA ENCRYPTAR Y VER LA PASSWORD
	
	public static void main(String[] args) {
		System.out.println("Pasword: "+ new BCryptPasswordEncoder().encode("12345"));
		
		//el token generado de cris desde este metodo con clic derecho y ejecutar 1 java application
		//'$2a$10$kKDysqb/y0D2cu3G.PzjmOIzMuM2.Nxqxs6I8STL2w55wF74w.bMu'
	 
		 
	}
	
	
	
	
	
	
	
}
