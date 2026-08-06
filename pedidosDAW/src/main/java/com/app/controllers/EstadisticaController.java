package com.app.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.app.services.EstadisticaService;

@RestController
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201"})
@RequestMapping("/api/estadisticas")
public class EstadisticaController {
	
	@Autowired
	private EstadisticaService service;
	
	@GetMapping("/top10ProdCant")
    public ResponseEntity<Map<String, Object>> listaTop10ProdCant(Model modelo) {
        return service.obtenerTop10ProductosMasVendidosUSP();
    }
	
	@GetMapping("/top10ProdCant/{mes}/{anio}")
	public ResponseEntity<Map<String, Object>> listaTop10ProdCantMesAnio(
			@PathVariable int mes,
	        @PathVariable int anio) 
	{
	    return service.obtenerTop10ProductosMasVendidosMesAnioUSP(mes, anio);
		
	}
	
	@GetMapping("/top10CatCant")
    public ResponseEntity<Map<String, Object>> listaTop10CatCant(Model modelo) {
        return service.obtenerTop10CategoriasMasVendidasUSP();
    }
	
	@GetMapping("/top10CatCant/{mes}/{anio}")
    public ResponseEntity<Map<String, Object>> listaTop10CatCantMesAnio(
    		@PathVariable int mes,
	        @PathVariable int anio) 
	{
        return service.obtenerTop10CategoriasMasVendidasMesAnioUSP(mes, anio);
    }
	
	@GetMapping("/PctVentasCat")
    public ResponseEntity<Map<String, Object>> listaPctVentasCat(Model modelo) {
        return service.obtenerPorcentajeVentaPorCategoriaUSP();
    }
	
	@GetMapping("/PctVentasCat/{mes}/{anio}")
    public ResponseEntity<Map<String, Object>> listaPctVentasCatMesAnio(
    		@PathVariable int mes,
	        @PathVariable int anio) 
	{
        return service.obtenerPorcentajeVentaPorCategoriaMesAnioUSP(mes, anio);
    }
	
	@GetMapping("/totalPedidos")
    public ResponseEntity<Map<String, Object>> obtenerTotalPedidos(Model modelo) {
        return service.obtenerTotalPedidos();
    }
	
	@GetMapping("/totalPedidos/{mes}/{anio}")
    public ResponseEntity<Map<String, Object>> obtenerTotalPedidosMesAnio(
    		@PathVariable int mes,
	        @PathVariable int anio) 
	{
        return service.obtenerTotalPedidosMesAnio(mes, anio);
    }
	
	@GetMapping("/anios-disponibles")
	public ResponseEntity<Map<String, Object>> listarAnios() {
	    return service.listarAniosDisponibles();
	}

	@GetMapping("/meses-disponibles/{anio}")
	public ResponseEntity<Map<String, Object>> listarMeses(@PathVariable int anio) {
	    return service.listarMesesPorAnio(anio);
	}
	
	@GetMapping("/top10compradores/{mes}/{anio}")
	public ResponseEntity<Map<String, Object>> getTop10UsuariosCompradores(
	        @PathVariable int mes,
	        @PathVariable int anio) {
	    return service.obtenerTop10UsuariosCompradores(mes, anio);
	}
	
	/*****************************************************************************/
	
	@GetMapping("/totalCosto")
	public ResponseEntity<Map<String, Object>> obtenerTotalCosto() {
	    return service.obtenerTotalCosto();
	}

	@GetMapping("/totalCosto/{mes}/{anio}")
	public ResponseEntity<Map<String, Object>> obtenerTotalCostoMesAnio(
	        @PathVariable int mes,
	        @PathVariable int anio) {
	    return service.obtenerTotalCostoMesAnio(mes, anio);
	}

	@GetMapping("/ganancia")
	public ResponseEntity<Map<String, Object>> obtenerGanancia() {
	    return service.obtenerGanancia();
	}

	@GetMapping("/ganancia/{mes}/{anio}")
	public ResponseEntity<Map<String, Object>> obtenerGananciaMesAnio(
	        @PathVariable int mes,
	        @PathVariable int anio) {
	    return service.obtenerGananciaMesAnio(mes, anio);
	}
	
	
	
}
