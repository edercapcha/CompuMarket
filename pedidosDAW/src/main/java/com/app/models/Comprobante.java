package com.app.models;

import java.util.Date;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

//@Data
@Entity
@Table(name = "comprobante")
@EntityListeners(AuditingEntityListener.class)
public class Comprobante {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idComprobante;
    private Long idPedido;
    private String tipo; // BOLETA
    private String numero;
    private Date fecha;
    private Double total;
    
	public Long getIdComprobante() {
		return idComprobante;
	}
	public void setIdComprobante(Long idComprobante) {
		this.idComprobante = idComprobante;
	}
	public Long getIdPedido() {
		return idPedido;
	}
	public void setIdPedido(Long idPedido) {
		this.idPedido = idPedido;
	}
	public String getTipo() {
		return tipo;
	}
	public void setTipo(String tipo) {
		this.tipo = tipo;
	}
	public String getNumero() {
		return numero;
	}
	public void setNumero(String numero) {
		this.numero = numero;
	}
	public Date getFecha() {
		return fecha;
	}
	public void setFecha(Date fecha) {
		this.fecha = fecha;
	}
	public Double getTotal() {
		return total;
	}
	public void setTotal(Double total) {
		this.total = total;
	}
    
    
}
