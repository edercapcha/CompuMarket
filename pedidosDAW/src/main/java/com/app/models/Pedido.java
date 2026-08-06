package com.app.models;

import java.time.LocalDateTime;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

//@Data
@Entity
@Table(name = "pedido")
@EntityListeners(AuditingEntityListener.class)
public class Pedido {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPedido;

    private int idUsuario;
    private double total;
    private String estado;
    private LocalDateTime fecha;
    @Column(name = "fecha_atendido")
    private LocalDateTime fechaAtendido;

    @Column(name = "fecha_enviado")
    private LocalDateTime fechaEnviado;
    

	public Long getIdPedido() {
		return idPedido;
	}

	public void setIdPedido(Long idPedido) {
		this.idPedido = idPedido;
	}

	public int getIdUsuario() {
		return idUsuario;
	}

	public void setIdUsuario(int idUsuario) {
		this.idUsuario = idUsuario;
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
	
	/*
    private LocalDateTime fechaAtendido;
    private LocalDateTime fechaEnviado;
    */
    
}
