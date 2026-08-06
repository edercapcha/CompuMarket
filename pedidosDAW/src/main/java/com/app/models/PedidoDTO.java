package com.app.models;

import java.time.LocalDateTime;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

//@Data
public class PedidoDTO {
	private Long idPedido;
	private String nombre;
	private String email;
	private String nomProducto;
	private String nomCategoria;
	private double precio;
	private int cantidad;
	private double total;
	@JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")  // Formato de fecha y hora
    private LocalDateTime fecha;
	/*
	@JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")  // Formato de fecha y hora
    private LocalDateTime fechaAtendido;
	@JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")  // Formato de fecha y hora
    private LocalDateTime fechaEnviado;
    */
	//private Date fecha;
	private String estado;
	
	
	public Long getIdPedido() {
		return idPedido;
	}
	public void setIdPedido(Long idPedido) {
		this.idPedido = idPedido;
	}
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getNomProducto() {
		return nomProducto;
	}
	public void setNomProducto(String nomProducto) {
		this.nomProducto = nomProducto;
	}
	public String getNomCategoria() {
		return nomCategoria;
	}
	public void setNomCategoria(String nomCategoria) {
		this.nomCategoria = nomCategoria;
	}
	public double getPrecio() {
		return precio;
	}
	public void setPrecio(double precio) {
		this.precio = precio;
	}
	public int getCantidad() {
		return cantidad;
	}
	public void setCantidad(int cantidad) {
		this.cantidad = cantidad;
	}
	public double getTotal() {
		return total;
	}
	public void setTotal(double total) {
		this.total = total;
	}
	public LocalDateTime getFecha() {
		return fecha;
	}
	public void setFecha(LocalDateTime fecha) {
		this.fecha = fecha;
	}
	public String getEstado() {
		return estado;
	}
	public void setEstado(String estado) {
		this.estado = estado;
	}
	
	
	
}
