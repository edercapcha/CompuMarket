package com.app.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig {

	@Bean
	public WebMvcConfigurer corsConfigurer() {
		return new WebMvcConfigurer() {
			@Override
			public void addCorsMappings(CorsRegistry registry) {
				registry.addMapping("/login")
					.allowedOrigins("http://localhost:4200", "http://localhost:4201")
					.allowedMethods("*")
					.allowedHeaders("*")  // Permite todos los encabezados
					.exposedHeaders("*");
				
				registry.addMapping("/api/**")
					.allowedOrigins("http://localhost:4200", "http://localhost:4201")
					.allowedMethods("*");
				
				registry.addMapping("/**") // Aplicar para todas las rutas
	                .allowedOrigins("http://localhost:4200", "http://localhost:4201") // Origen de Angular
	                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // Métodos permitidos
	                .allowedHeaders("Authorization", "*") // Permitir encabezados, incluyendo 'Authorization'
                    .exposedHeaders("Authorization");  // Exponer el encabezado 'Authorization'
				
				registry.addMapping("/auth/**")
				    .allowedOrigins("http://localhost:4200", "http://localhost:4201")
				    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
				    .allowedHeaders("*")
				    .exposedHeaders("Authorization");
				
			}
		};
	}
	
}
