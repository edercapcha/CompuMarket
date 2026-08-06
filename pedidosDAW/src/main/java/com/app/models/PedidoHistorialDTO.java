package com.app.models;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

//@Data
public class PedidoHistorialDTO {
	private Long idPedido;
    private LocalDateTime fecha;
    private LocalDateTime fechaAtendido;
    private LocalDateTime fechaEnviado;
    private double total;
    private String estado;
    private String metodo;
    private String numeroComprobante;
    private String nombreCliente;
    private String correoCliente;
    private List<DetallePedidoUsuarioDTO> detalles;
    
    
	public Long getIdPedido() {
		return idPedido;
	}
	public void setIdPedido(Long idPedido) {
		this.idPedido = idPedido;
	}
	public LocalDateTime getFecha() {
		return fecha;
	}
	public void setFecha(LocalDateTime fecha) {
		this.fecha = fecha;
	}
	public LocalDateTime getFechaAtendido() {
		return fechaAtendido;
	}
	public void setFechaAtendido(LocalDateTime fechaAtendido) {
		this.fechaAtendido = fechaAtendido;
	}
	public LocalDateTime getFechaEnviado() {
		return fechaEnviado;
	}
	public void setFechaEnviado(LocalDateTime fechaEnviado) {
		this.fechaEnviado = fechaEnviado;
	}
	public double getTotal() {
		return total;
	}
	public void setTotal(double total) {
		this.total = total;
	}
	public String getEstado() {
		return estado;
	}
	public void setEstado(String estado) {
		this.estado = estado;
	}
	public String getMetodo() {
		return metodo;
	}
	public void setMetodo(String metodo) {
		this.metodo = metodo;
	}
	public String getNumeroComprobante() {
		return numeroComprobante;
	}
	public void setNumeroComprobante(String numeroComprobante) {
		this.numeroComprobante = numeroComprobante;
	}
	public String getNombreCliente() {
		return nombreCliente;
	}
	public void setNombreCliente(String nombreCliente) {
		this.nombreCliente = nombreCliente;
	}
	public String getCorreoCliente() {
		return correoCliente;
	}
	public void setCorreoCliente(String correoCliente) {
		this.correoCliente = correoCliente;
	}
	public List<DetallePedidoUsuarioDTO> getDetalles() {
		return detalles;
	}
	public void setDetalles(List<DetallePedidoUsuarioDTO> detalles) {
		this.detalles = detalles;
	}
    
    
}
