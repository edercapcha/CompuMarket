package com.app.models;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString

public class OrdenCompraDTO {
	private Long idProveedor;
	private String condicionPago;
	private String metodoPago;
	private List<DetalleOrdenCompraDTO> detalles;
	
	
}
