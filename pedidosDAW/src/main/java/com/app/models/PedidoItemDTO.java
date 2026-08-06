package com.app.models;

import java.util.List;
//import com.app.models.CarritoItemDTO;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/*@Data*/

public class PedidoItemDTO {
    
    private int idUsuario;
    private List<CarritoItemDTO> carrito;
    
    
    
    
	public int getIdUsuario() {
		return idUsuario;
	}
	public void setIdUsuario(int idUsuario) {
		this.idUsuario = idUsuario;
	}
	public List<CarritoItemDTO> getCarrito() {
		return carrito;
	}
	public void setCarrito(List<CarritoItemDTO> carrito) {
		this.carrito = carrito;
	}

    
    
}
