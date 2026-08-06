package com.app.models;

import lombok.Data;

/*@Data*/
public class ProductoIARequest {
	
	private String categoria;
    private String titulo;
	public String getCategoria() {
		return categoria;
	}
	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}
	public String getTitulo() {
		return titulo;
	}
	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}
	
    
    
}
