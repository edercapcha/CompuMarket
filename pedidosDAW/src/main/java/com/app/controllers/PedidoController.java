package com.app.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.models.Pedido;
import com.app.models.PedidoItemDTO;
import com.app.services.PedidoService;

@RestController
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201"})
@RequestMapping("/api/pedidos")
public class PedidoController {
	
	@Autowired
    private PedidoService service;
	
	@PostMapping
	public ResponseEntity<Map<String, Object>> agregar(@RequestBody PedidoItemDTO pedidoItemDTO) {
	    // Llamamos al service con el carrito y el idUsuario
		return service.agregarPedidos(pedidoItemDTO.getCarrito(), pedidoItemDTO.getIdUsuario());
	    
	}
	
	@GetMapping("/historialusuario/{id}")
    public ResponseEntity<Map<String, Object>> listaHistorialUsuario(@PathVariable("id") Long id) {
        return service.obtenerHistorialPedidosUsuarioUSP(id);
    }
	
	
	@GetMapping("/usp")
    public ResponseEntity<Map<String, Object>> lista(Model modelo) {
        return service.obtenerPedidosUSP();
    }
	
	@PutMapping ("/{id}")
	public ResponseEntity<Map<String, Object>> editar(@RequestBody Pedido pedido, @PathVariable Long id){
		return service.actualizaPedidoEstado(pedido, id);
	}
	
	@GetMapping("/comprobante/{idPedido}")
	public ResponseEntity<Map<String, Object>> obtenerComprobante(@PathVariable Long idPedido) {
	    return service.obtenerComprobante(idPedido);
	}
	
}

