package com.app.services;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;

import com.app.models.CarritoItemDTO;
import com.app.models.Pedido;


public interface PedidoService {
	
	public ResponseEntity<Map<String, Object>> agregarPedidos(List<CarritoItemDTO> carrito, int idUsuario);
	//public ResponseEntity<Map<String, Object>> agregarPedidos(List<Pedido> pedido);
	
	public ResponseEntity<Map<String, Object>> obtenerHistorialPedidosUsuarioUSP(Long id);
	
	public ResponseEntity<Map<String, Object>> obtenerPedidosUSP();
	public ResponseEntity<Map<String, Object>> actualizaPedidoEstado(Pedido pedido, Long id);
	
	public ResponseEntity<Map<String, Object>> obtenerComprobante(Long idPedido);
	
	
	
}
