package com.app.servicesImpl;


import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.app.models.CategoriaEstadisticaDTO;
import com.app.models.CategoriaVentaPieDTO;
import com.app.models.ProductoEstadisticoDTO;
import com.app.repository.EstadisticaRepository;
import com.app.services.EstadisticaService;

@Service
public class EstadisticaServiceImpl implements EstadisticaService{
	
	@Autowired
	private EstadisticaRepository dao;
	
	@Autowired
	private JdbcTemplate jdbcTemplate;
	
	
	@Override
	public ResponseEntity<Map<String, Object>> obtenerTop10ProductosMasVendidosUSP() {
		Map<String, Object> respuesta = new HashMap<>();
		
		List<Object[]> result = dao.listarTop10ProductosMasVendidos();
		//System.out.println(result);
		if(!result.isEmpty() ) {
			
			List<ProductoEstadisticoDTO> listProdStsDTO = new ArrayList<>();
			
			for (Object[] fila : result) {
				ProductoEstadisticoDTO prodStsDTO = new ProductoEstadisticoDTO();
				//cualquier dato sea numerico y lo convierto a long
				prodStsDTO.setIdProducto(((Number) fila[0]).longValue()); 
				prodStsDTO.setNomProducto((String) fila[1]);
				prodStsDTO.setCantidad(((Number) fila[2]).longValue());
								
					        	
				listProdStsDTO.add(prodStsDTO);
				
	        }
			
			//System.out.println("Estadisticas: " + listProdStsDTO.size());
			
			respuesta.put("mensaje", "Productos mas vendidos");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("datos", listProdStsDTO);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "No existen registros");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}
	
	
	@Override
	public ResponseEntity<Map<String, Object>> obtenerTop10CategoriasMasVendidasUSP() {
		Map<String, Object> respuesta = new HashMap<>();
		
		List<Object[]> result = dao.listarTop10CategoriasMasVendidas();
		//System.out.println(result);
		if(!result.isEmpty() ) {
			
			List<CategoriaEstadisticaDTO> listCatStsDTO = new ArrayList<>();
			
			for (Object[] fila : result) {
				CategoriaEstadisticaDTO catStsDTO = new CategoriaEstadisticaDTO();
				//cualquier dato sea numerico y lo convierto a long
				catStsDTO.setIdCategoria(((Number) fila[0]).longValue()); 
				catStsDTO.setNomCategoria((String) fila[1]);
				catStsDTO.setCantidad(((Number) fila[2]).longValue());
								
					        	
				listCatStsDTO.add(catStsDTO);
				
	        }
			
			//System.out.println("Estadisticas: " + listProdStsDTO.size());
			
			respuesta.put("mensaje", "Categorias mas vendidas");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("datos", listCatStsDTO);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "No existen registros");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}


	@Override
	public ResponseEntity<Map<String, Object>> obtenerPorcentajeVentaPorCategoriaUSP() {
		Map<String, Object> respuesta = new HashMap<>();
		
		List<Object[]> result = dao.listarPorcentajeVentasPorCategoria();
		//System.out.println(result);
		if(!result.isEmpty() ) {
			
			List<CategoriaVentaPieDTO> listCatVentaPieDTO = new ArrayList<>();
			
			for (Object[] fila : result) {
				CategoriaVentaPieDTO catVentaPieDTO = new CategoriaVentaPieDTO();
				//cualquier dato sea numerico y lo convierto a long
				//catVentaPieDTO.setIdCategoria(((Number) fila[0]).longValue()); 
				catVentaPieDTO.setNomCategoria((String) fila[1]);
				catVentaPieDTO.setTotal((Double) fila[2]);
								
					        	
				listCatVentaPieDTO.add(catVentaPieDTO);
				
	        }
			
			//System.out.println("Estadisticas: " + listProdStsDTO.size());
			
			respuesta.put("mensaje", "Categorias mas vendidas");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("datos", listCatVentaPieDTO);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "No existen registros");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}


	@Override
	public ResponseEntity<Map<String, Object>> obtenerTop10ProductosMasVendidosMesAnioUSP(int mes, int anio) {
		Map<String, Object> respuesta = new HashMap<>();
		
		List<Object[]> result = dao.listarTop10ProductosMasVendidosMesAnio(mes, anio);
		//System.out.println(result);
		if(!result.isEmpty() ) {
			
			List<ProductoEstadisticoDTO> listProdStsDTO = new ArrayList<>();
			
			for (Object[] fila : result) {
				ProductoEstadisticoDTO prodStsDTO = new ProductoEstadisticoDTO();
				//cualquier dato sea numerico y lo convierto a long
				prodStsDTO.setIdProducto(((Number) fila[0]).longValue()); 
				prodStsDTO.setNomProducto((String) fila[1]);
				prodStsDTO.setCantidad(((Number) fila[2]).longValue());
								
					        	
				listProdStsDTO.add(prodStsDTO);
				
	        }
			
			//System.out.println("Estadisticas: " + listProdStsDTO.size());
			
			respuesta.put("mensaje", "Productos mas vendidos");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("datos", listProdStsDTO);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "No existen registros");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}


	@Override
	public ResponseEntity<Map<String, Object>> obtenerTop10CategoriasMasVendidasMesAnioUSP(int mes, int anio) {
		Map<String, Object> respuesta = new HashMap<>();
		
		List<Object[]> result = dao.listarTop10CategoriasMasVendidasMesAnio(mes, anio);
		//System.out.println(result);
		if(!result.isEmpty() ) {
			
			List<CategoriaEstadisticaDTO> listCatStsDTO = new ArrayList<>();
			
			for (Object[] fila : result) {
				CategoriaEstadisticaDTO catStsDTO = new CategoriaEstadisticaDTO();
				//cualquier dato sea numerico y lo convierto a long
				catStsDTO.setIdCategoria(((Number) fila[0]).longValue()); 
				catStsDTO.setNomCategoria((String) fila[1]);
				catStsDTO.setCantidad(((Number) fila[2]).longValue());
								
					        	
				listCatStsDTO.add(catStsDTO);
				
	        }
			
			//System.out.println("Estadisticas: " + listProdStsDTO.size());
			
			respuesta.put("mensaje", "Categorias mas vendidas");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("datos", listCatStsDTO);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "No existen registros");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}


	@Override
	public ResponseEntity<Map<String, Object>> obtenerPorcentajeVentaPorCategoriaMesAnioUSP(int mes, int anio) {
		Map<String, Object> respuesta = new HashMap<>();
		
		List<Object[]> result = dao.listarPorcentajeVentasPorCategoriaMesAnio(mes, anio);
		//System.out.println(result);
		if(!result.isEmpty() ) {
			
			List<CategoriaVentaPieDTO> listCatVentaPieDTO = new ArrayList<>();
			
			for (Object[] fila : result) {
				CategoriaVentaPieDTO catVentaPieDTO = new CategoriaVentaPieDTO();
				//cualquier dato sea numerico y lo convierto a long
				//catVentaPieDTO.setIdCategoria(((Number) fila[0]).longValue()); 
				catVentaPieDTO.setNomCategoria((String) fila[1]);
				catVentaPieDTO.setTotal((Double) fila[2]);
								
					        	
				listCatVentaPieDTO.add(catVentaPieDTO);
				
	        }
			
			//System.out.println("Estadisticas: " + listProdStsDTO.size());
			
			respuesta.put("mensaje", "Categorias mas vendidas");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.OK);
			respuesta.put("datos", listCatVentaPieDTO);
			return ResponseEntity.status(HttpStatus.OK).body(respuesta);
		}else {
			respuesta.put("mensaje", "No existen registros");
			respuesta.put("fecha", new Date());
			respuesta.put("status", HttpStatus.NOT_FOUND);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
		}
	}


	@Override
	public ResponseEntity<Map<String, Object>> obtenerTotalPedidos() {
		Double total = dao.obtenerTotalPedidosRepo();
	    Map<String, Object> respuesta = new HashMap<>();
	    respuesta.put("total", total != null ? total : 0.0);
	    return ResponseEntity.ok(respuesta);
	}


	@Override
	public ResponseEntity<Map<String, Object>> obtenerTotalPedidosMesAnio(int mes, int anio) {
		Double total = dao.obtenerTotalPedidosMesAnioRepo(mes, anio);
	    Map<String, Object> respuesta = new HashMap<>();
	    respuesta.put("total", total != null ? total : 0.0);
	    return ResponseEntity.ok(respuesta);
	}


	@Override
	public ResponseEntity<Map<String, Object>> listarAniosDisponibles() {
		Map<String, Object> respuesta = new HashMap<>();
	    List<Integer> lista = dao.listarAniosDisponibles();

	    if (lista.isEmpty()) {
	        respuesta.put("mensaje", "No existen años disponibles");
	        respuesta.put("status", HttpStatus.NOT_FOUND);
	        respuesta.put("datos", lista);
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
	    }

	    respuesta.put("mensaje", "Lista de años");
	    respuesta.put("status", HttpStatus.OK);
	    respuesta.put("datos", lista);

	    return ResponseEntity.ok(respuesta);
	}


	@Override
	public ResponseEntity<Map<String, Object>> listarMesesPorAnio(int anio) {
		Map<String, Object> respuesta = new HashMap<>();
	    List<Integer> lista = dao.listarMesesPorAnio(anio);

	    if (lista.isEmpty()) {
	        respuesta.put("mensaje", "No existen meses para el año seleccionado");
	        respuesta.put("status", HttpStatus.NOT_FOUND);
	        respuesta.put("datos", lista);
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
	    }

	    respuesta.put("mensaje", "Lista de meses");
	    respuesta.put("status", HttpStatus.OK);
	    respuesta.put("datos", lista);

	    return ResponseEntity.ok(respuesta);
	}


	@Override
	public ResponseEntity<Map<String, Object>> obtenerTop10UsuariosCompradores(int mes, int anio) {
		Map<String, Object> response = new HashMap<>();
	    try {
	        List<Object[]> rows = dao.getTop10UsuariosCompradores(mes, anio);
	        List<Map<String, Object>> resultado = new ArrayList<>();

	        for (Object[] row : rows) {
	            Map<String, Object> map = new LinkedHashMap<>();
	            map.put("id_usuario",     row[0]);
	            map.put("nombre",         row[1]);
	            map.put("apellido",       row[2]);
	            map.put("email",          row[3]);
	            map.put("total_pedidos",  row[4]);
	            map.put("total_unidades", row[5]);
	            map.put("total_gastado",  row[6]);
	            resultado.add(map);
	        }

	        response.put("top10usuarios", resultado);
	        return ResponseEntity.ok(response);

	    } catch (Exception e) {
	        response.put("error", e.getMessage());
	        return ResponseEntity.internalServerError().body(response);
	    }
	}


	@Override
	public ResponseEntity<Map<String, Object>> obtenerTotalCosto() {
		Double totalCosto = dao.obtenerTotalCostoRepo();
	    Map<String, Object> respuesta = new HashMap<>();
	    respuesta.put("totalCosto", totalCosto != null ? totalCosto : 0.0);
	    return ResponseEntity.ok(respuesta);
	}


	@Override
	public ResponseEntity<Map<String, Object>> obtenerTotalCostoMesAnio(int mes, int anio) {
		Double totalCosto = dao.obtenerTotalCostoMesAnioRepo(mes, anio);
	    Map<String, Object> respuesta = new HashMap<>();
	    respuesta.put("totalCosto", totalCosto != null ? totalCosto : 0.0);
	    return ResponseEntity.ok(respuesta);
	}


	@Override
	public ResponseEntity<Map<String, Object>> obtenerGanancia() {
		List<Object[]> result = dao.obtenerGananciaRepo();
	    Map<String, Object> respuesta = new HashMap<>();
	    
	    if (!result.isEmpty()) {
	        Object[] fila = result.get(0);
	        Double ganancia = ((Number) fila[2]).doubleValue();
	        respuesta.put("ganancia", ganancia != null ? ganancia : 0.0);
	    } else {
	        respuesta.put("ganancia", 0.0);
	    }
	    
	    return ResponseEntity.ok(respuesta);
	}


	@Override
	public ResponseEntity<Map<String, Object>> obtenerGananciaMesAnio(int mes, int anio) {
		List<Object[]> result = dao.obtenerGananciaMesAnioRepo(mes, anio);
	    Map<String, Object> respuesta = new HashMap<>();
	    
	    if (!result.isEmpty()) {
	        Object[] fila = result.get(0);
	        Double ganancia = ((Number) fila[2]).doubleValue();
	        respuesta.put("ganancia", ganancia != null ? ganancia : 0.0);
	    } else {
	        respuesta.put("ganancia", 0.0);
	    }
	    
	    return ResponseEntity.ok(respuesta);
	}


}
