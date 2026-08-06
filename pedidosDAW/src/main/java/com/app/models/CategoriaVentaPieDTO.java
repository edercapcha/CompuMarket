package com.app.models;

import lombok.Data;

//@Data
public class CategoriaVentaPieDTO {
	
	//private Long idCategoria;
	private String nomCategoria;
	private Double total;
	
	
	public String getNomCategoria() {
		return nomCategoria;
	}
	public void setNomCategoria(String nomCategoria) {
		this.nomCategoria = nomCategoria;
	}
	public Double getTotal() {
		return total;
	}
	public void setTotal(Double total) {
		this.total = total;
	}
	
	
}
