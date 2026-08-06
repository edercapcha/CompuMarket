package com.app.servicesImpl;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.app.models.Comprobante;
import com.app.models.Pago;
import com.app.models.Pedido;
import com.app.repository.ComprobanteRepository;
import com.app.repository.PagoRepository;
import com.app.repository.PedidoRepository;
import com.app.services.PagoService;

@Service
public class PagoServiceImpl implements PagoService{
	
	@Autowired
    private PagoRepository pagoDao;
	
	@Autowired
    private PedidoRepository pedidoDao;
	
	@Autowired
	private ComprobanteRepository comprobanteDao;

	@Override
	public ResponseEntity<Map<String, Object>> registrarPago(Long idPedido, String metodo) {
		Map<String, Object> respuesta = new HashMap<>();

        // Validar si existe el pedido
        Optional<Pedido> pedidoOpt = pedidoDao.findById(idPedido);

        if (!pedidoOpt.isPresent()) {
            respuesta.put("mensaje", "Pedido no existe");
            respuesta.put("status", HttpStatus.NOT_FOUND);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
        }

        // Crear pago
        Pago pago = new Pago();
        pago.setIdPedido(idPedido);
        pago.setMetodo(metodo);
        pago.setEstado("PAGADO");
        pago.setFecha(new Date());

        pagoDao.save(pago);
        
        Comprobante comp = new Comprobante();
        comp.setIdPedido(idPedido);
        comp.setTipo("BOLETA");
        comp.setNumero("B001-" + System.currentTimeMillis());
        comp.setFecha(new Date());
        comp.setTotal(pedidoOpt.get().getTotal());

        comprobanteDao.save(comp);

        respuesta.put("mensaje", "Pago registrado correctamente");
        respuesta.put("pago", pago);
        respuesta.put("status", HttpStatus.OK);

        return ResponseEntity.ok(respuesta);
	}

}
