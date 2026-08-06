package com.app.models;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode
@Entity
@Table(name = "detalle_orden_compra")
@EntityListeners(AuditingEntityListener.class)
public class DetalleOrdenCompra {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long idDetalleCompra;
	private Long idOrdenCompra;
	private Long idProducto;
	private Integer cantidad;
	private double costoUnitario;
	private double subtotal;
}
