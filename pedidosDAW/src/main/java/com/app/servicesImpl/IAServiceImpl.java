package com.app.servicesImpl;


import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.app.models.ProductoIARequest;
import com.app.repository.InteligenciaRepository;
import com.app.services.IAService;

import org.springframework.beans.factory.annotation.Value; //openAI


@Service
public class IAServiceImpl implements IAService{
	
	@Autowired
    private InteligenciaRepository dao;
	
	//OPENAI
	@Value("${openai.api.key}")
	private String openaiApiKey;
	
	//SERPAPI
	@Value("${serpapi.api-key}")
	private String serpApiKey;
	
	//GOOGLE CUSTOM SEARCH
	/*
	@Value("${google.search.api-key}")
	private String googleSearchApiKey;

	@Value("${google.search.cx}")
	private String googleSearchCx;
	*/
	
	@Override
	public ResponseEntity<Map<String, Object>> listarProductosSinVentas() {
		Map<String, Object> respuesta = new HashMap<>();

        List<Object[]> lista = dao.listarProductosSinVentas();

        if (!lista.isEmpty()) {

            respuesta.put("mensaje", "Productos que no han tenido ventas");
            respuesta.put("fecha", new Date());
            respuesta.put("status", HttpStatus.OK);
            respuesta.put("productos", lista);

            return ResponseEntity.status(HttpStatus.OK).body(respuesta);

        } else {

            respuesta.put("mensaje", "No existen productos sin ventas");
            respuesta.put("fecha", new Date());
            respuesta.put("status", HttpStatus.NOT_FOUND);

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
        }
	}

	@Override
	public ResponseEntity<Map<String, Object>> listarProductosBajoStock() {
		Map<String, Object> respuesta = new HashMap<>();

	    List<Object[]> lista = dao.listarProductosBajoStock();

	    if (!lista.isEmpty()) {

	        respuesta.put("mensaje", "Productos con bajo stock");
	        respuesta.put("fecha", new Date());
	        respuesta.put("status", HttpStatus.OK);
	        respuesta.put("productos", lista);

	        return ResponseEntity.status(HttpStatus.OK).body(respuesta);

	    } else {

	        respuesta.put("mensaje", "No existen productos con bajo stock");
	        respuesta.put("fecha", new Date());
	        respuesta.put("status", HttpStatus.NOT_FOUND);

	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
	    }
	}

	@Override
	public ResponseEntity<Map<String, Object>> listarProductosBajaRotacion() {
		Map<String, Object> respuesta = new HashMap<>();

	    try {

	        List<Object[]> lista = dao.listarProductosBajaRotacion();

	        respuesta.put("mensaje", "Productos con baja rotación obtenidos correctamente");
	        respuesta.put("fecha", new Date());
	        respuesta.put("status", HttpStatus.OK);
	        respuesta.put("productos", lista);

	        return ResponseEntity.status(HttpStatus.OK).body(respuesta);

	    } catch (Exception e) {

	    	respuesta.put("mensaje", "Error al obtener productos con baja rotación");
	    	respuesta.put("fecha", new Date());
	        respuesta.put("status", HttpStatus.NOT_FOUND);

	    	return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
	    }
	}

	@Override
	public ResponseEntity<Map<String, Object>> obtenerResumenIA() {
		Map<String, Object> response = new HashMap<>();

	    try {

	        int totalSinVentas = dao.listarProductosSinVentas().size();
	        int totalBajoStock = dao.listarProductosBajoStock().size();
	        int totalBajaRotacion = dao.listarProductosBajaRotacion().size();

	        List<String> alertas = new ArrayList<>();

	        if(totalSinVentas > 0){
	            alertas.add(totalSinVentas + " productos no tienen ventas");
	        }

	        if(totalBajoStock > 0){
	            alertas.add(totalBajoStock + " productos tienen bajo stock");
	        }

	        if(totalBajaRotacion > 0){
	            alertas.add(totalBajaRotacion + " productos tienen baja rotación");
	        }

	        response.put("alertas", alertas);
	        response.put("fecha", new Date());
	        response.put("status", HttpStatus.OK);

	        return ResponseEntity.ok(response);

	    } catch (Exception e) {

	        response.put("mensaje", "Error al generar resumen");
	        response.put("error", e.getMessage());

	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	}

	@Override
	public ResponseEntity<Map<String, Object>> generarAnalisisIA() {
		Map<String, Object> response = new HashMap<>();

	    try {

	        List<Object[]> sinVentas = dao.listarProductosSinVentas();
	        List<Object[]> bajoStock = dao.listarProductosBajoStock();
	        List<Object[]> bajaRotacion = dao.listarProductosBajaRotacion();

	        StringBuilder contexto = new StringBuilder();

	        contexto.append("Reporte del sistema ecommerce:\n\n");

	        contexto.append("Productos sin ventas:\n");
	        for(Object[] p : sinVentas){
	            contexto.append("- ")
	                    .append(p[1])
	                    .append(" stock: ").append(p[2])
	                    .append(" precio: ").append(p[3])
	                    .append("\n");
	        }

	        contexto.append("\nProductos con bajo stock:\n");
	        for(Object[] p : bajoStock){
	            contexto.append("- ")
	            		.append(p[1])
	                    .append(" stock: ").append(p[2])
	                    .append(" precio: ").append(p[3])
	                    .append("\n");
	        }

	        contexto.append("\nProductos con baja rotación:\n");
	        for(Object[] p : bajaRotacion){
	            contexto.append("- ")
	                    .append(p[1])
	                    .append(" stock: ").append(p[2])
	                    .append(" precio: ").append(p[3])
	                    .append(" ventas: ").append(p[4])
	                    .append("\n");
	        }

	        String prompt = """
	        		Analiza el siguiente reporte de ecommerce.

	        		CATEGORIAS:
	        		SIN_VENTAS | BAJA_ROTACION | BAJO_STOCK

	        		PRIORIDAD:
	        		1) SIN_VENTAS
	        		2) BAJA_ROTACION
	        		3) BAJO_STOCK

	        		REGLAS:
	        		- Máx 80 palabras
	        		- Respuesta directa y accionable
	        		- Usar SOLO datos del reporte
	        		- NO inventar números, precios ni porcentajes
	        		- NO asumir demanda
	        		- NO eliminar productos
	        		- NO usar la palabra "liquidar"
	        		- Usar en su lugar: "reducir inventario" o "dar salida comercial"
	        		- NO mezclar categorías
	        		- Cada acción debe mencionar producto y categoría
	        		- Sin introducciones ni explicaciones externas

	        		FORMATO OBLIGATORIO:

	        		PROBLEMAS:
	        		- (máx 3 claros y basados en datos)

	        		ACCIONES:
	        		- (máx 5, producto + acción + categoría)

	        		DECISION:
	        		- (1 decisión basada en prioridad real)

	        		Si no puedes cumplir las reglas, responde: DATOS INSUFICIENTES

	        		Reporte:
	        		""" + contexto.toString();

	        // =============================
	        // LLAMADA DIRECTA A OLLAMA
	        // =============================

	        Map<String, Object> body = new HashMap<>();
	        body.put("model", "llama3.2");
	        body.put("prompt", prompt);
	        body.put("stream", false);

	        HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

	        HttpEntity<Map<String, Object>> entity =
	                new HttpEntity<>(body, headers);

	        RestTemplate restTemplate = new RestTemplate();

	        ResponseEntity<Map> ollamaResponse =
	                restTemplate.postForEntity(
	                        "http://localhost:11434/api/generate",
	                        entity,
	                        Map.class
	                );

	        Map<String, Object> responseBody = ollamaResponse.getBody();

	        String analisisIA = "No se pudo generar análisis";

	        if(responseBody != null && responseBody.containsKey("response")){
	            analisisIA = responseBody.get("response").toString().trim();
	        }

	        // =============================

	        response.put("analisisIA", analisisIA);
	        response.put("fecha", new Date());
	        response.put("status", HttpStatus.OK);

	        return ResponseEntity.ok(response);

	    } catch (Exception e) {

	        response.put("mensaje", "Error al generar análisis IA");
	        response.put("error", e.getMessage());

	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	}

	

	@Override
	public ResponseEntity<Map<String, Object>> generarAnalisisOpenAI() {

	    Map<String, Object> response = new HashMap<>();

	    try {

	        List<Object[]> sinVentas = dao.listarProductosSinVentas();
	        List<Object[]> bajoStock = dao.listarProductosBajoStock();
	        List<Object[]> bajaRotacion = dao.listarProductosBajaRotacion();
	        
	        /******  Búsqueda de precios ******/
	        Map<String, Map<String, Object>> preciosMercado = new LinkedHashMap<>();

	        List<Object[]> productosParaComparar = new ArrayList<>();
	        productosParaComparar.addAll(sinVentas);
	        productosParaComparar.addAll(bajoStock);
	        productosParaComparar.addAll(bajaRotacion);

	        int limite = 5;
	        int contador = 0;
	        for (Object[] p : productosParaComparar) {
	            if (contador >= limite) break;
	            String nombreProducto = p[1].toString();
	            double precioPropio = ((Number) p[3]).doubleValue();
	            preciosMercado.put(nombreProducto, buscarPreciosSerpApi(nombreProducto, precioPropio));
	            contador++;
	        }
	        /***************************/

	        StringBuilder contexto = new StringBuilder();

	        contexto.append("Reporte del sistema ecommerce:\n\n");

	        contexto.append("Productos sin ventas:\n");
	        for (Object[] p : sinVentas) {
	            contexto.append("- ")
	                    .append(p[1])
	                    .append(" stock: ").append(p[2])
	                    .append(" precio: ").append(p[3])
	                    .append("\n");
	        }

	        contexto.append("\nProductos con bajo stock:\n");
	        for (Object[] p : bajoStock) {
	            contexto.append("- ")
	                    .append(p[1])
	                    .append(" stock: ").append(p[2])
	                    .append(" precio: ").append(p[3])
	                    .append("\n");
	        }

	        contexto.append("\nProductos con baja rotación:\n");
	        for (Object[] p : bajaRotacion) {
	            contexto.append("- ")
	                    .append(p[1])
	                    .append(" stock: ").append(p[2])
	                    .append(" precio: ").append(p[3])
	                    .append(" ventas: ").append(p[4])
	                    .append("\n");
	        }
	        
	        contexto.append("\nResultados de búsqueda de precios (competencia):\n");
	        for (Map.Entry<String, Map<String, Object>> entry : preciosMercado.entrySet()) {
	            Map<String, Object> datos = entry.getValue();
	            contexto.append("Producto: ").append(entry.getKey()).append("\n");
	            contexto.append("  Precio mínimo encontrado en mercado: ").append(datos.get("precioMinMercado")).append("\n");
	            contexto.append("  Precio máximo encontrado en mercado: ").append(datos.get("precioMaxMercado")).append("\n");
	            contexto.append("  Situación YA CALCULADA (usar tal cual, no recalcular): ").append(datos.get("situacion")).append("\n");
	        }
	        
	        // 👇 AQUÍ VA EL PRINT, JUSTO DESPUÉS DE TERMINAR EL CONTEXTO Y ANTES DEL PROMPT 👇
	        System.out.println("===== CONTEXTO ENVIADO A LA IA =====");
	        System.out.println(contexto.toString());
	        System.out.println("=====================================");

	        String prompt = """
	        	    Analiza el siguiente reporte del sistema ecommerce y responde SOLO con un JSON válido, sin texto extra, sin markdown, sin backticks.

	        	    FORMATO EXACTO:
	        	    {
	        	      "resumen": "Una frase ejecutiva de máx 20 palabras",
	        	      "problemas": [
	        	        {"categoria": "SIN_VENTAS|BAJA_ROTACION|BAJO_STOCK", "producto": "nombre", "detalle": "descripción corta"}
	        	      ],
	        	      "acciones": [
	        	        {"prioridad": 1, "producto": "nombre", "accion": "qué hacer", "categoria": "SIN_VENTAS|BAJA_ROTACION|BAJO_STOCK"}
	        	      ],
	        	      "decision": "La acción más prioritaria en una frase",
	        	      "urgencia": "ALTA|MEDIA|BAJA",
	        	      "comparacionPrecios": [
	        	        {
	        	          "producto": "nombre exacto del producto analizado",
	        	          "precioPropio": 0000.00,
	        	          "precioMercadoAprox": "rango o valor aproximado encontrado, ej. S/. 900 - S/. 2,900",
	        	          "situacion": "MAS_BARATO|MAS_CARO|SIMILAR",
	        	          "recomendacion": "sugerencia breve de ajuste de precio o de mantenerlo"
	        	        }
	        	      ]
	        	    }

	        	    REGLAS:
	        	    - Solo datos del reporte, no inventar números
	        	    - Max 3 problemas, max 5 acciones, 1 decision
	        	    - No usar "liquidar", usar: reducir inventario / dar salida comercial / promocionar
	        	    - Para "comparacionPrecios", usa ÚNICAMENTE los productos que tengan resultados de búsqueda de precios en el reporte
	        	    - Si los precios de la competencia varían mucho entre sí (por posibles diferencias de especificaciones), acláralo brevemente en "recomendacion" en vez de asumir que son el mismo producto exacto
	        	    - Si un producto no tiene resultados de búsqueda, no lo incluyas en "comparacionPrecios"
	        	    - Para "situacion" en comparacionPrecios, usa EXACTAMENTE el valor "Situación YA CALCULADA" que viene en el reporte para cada producto. NO la recalcules ni la interpretes de otra forma.
	        	    - Responde SOLO el JSON, nada más
	        	    

	        	    Reporte:
	        	    """ + contexto.toString();

	        // =========================
	        // OPENAI REQUEST
	        // =========================

	        RestTemplate restTemplate = new RestTemplate();

	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.APPLICATION_JSON);
	        headers.setBearerAuth(openaiApiKey);

	        Map<String, Object> message = new HashMap<>();
	        message.put("role", "user");
	        message.put("content", prompt);

	        Map<String, Object> body = new HashMap<>();
	        body.put("model", "gpt-4o-mini");
	        body.put("messages", List.of(message));
	        body.put("temperature", 0.3);

	        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

	        ResponseEntity<Map> openaiResponse = restTemplate.postForEntity(
	                "https://api.openai.com/v1/chat/completions",
	                entity,
	                Map.class
	        );

	        Map<String, Object> bodyResponse = openaiResponse.getBody();

	        String analisisIA = "No se pudo generar análisis";

	        if (bodyResponse != null) {
	            List<Map<String, Object>> choices =
	                    (List<Map<String, Object>>) bodyResponse.get("choices");

	            if (choices != null && !choices.isEmpty()) {
	                Map<String, Object> msg =
	                        (Map<String, Object>) choices.get(0).get("message");

	                analisisIA = msg.get("content").toString().trim();
	            }
	        }

	        response.put("analisisIA", analisisIA);
	        response.put("fecha", new Date());
	        response.put("status", HttpStatus.OK);

	        return ResponseEntity.ok(response);

	    } catch (Exception e) {

	        response.put("mensaje", "Error al generar análisis OpenAI");
	        response.put("error", e.getMessage());

	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	}
	
	
	@Override
	public ResponseEntity<Map<String, Object>> generarDescripcionProducto(ProductoIARequest request) {
	
		try {

            // 1️ Construir prompt
            String prompt = """
                    Eres un experto en marketing digital.
                    Genera una descripción comercial atractiva para ecommerce.

                    Categoría: %s
                    Producto: %s

                    Máximo 15 palabras.
                    Sin emojis.
                    """.formatted(request.getCategoria(), request.getTitulo());

            // 2️ Crear cuerpo para Ollama
            Map<String, Object> body = new HashMap<>();
            body.put("model", "llama3.2");
            body.put("prompt", prompt);
            body.put("stream", false);

            // 3️ Configurar headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity =
                    new HttpEntity<>(body, headers);

            // 4️ Llamar a Ollama
            RestTemplate restTemplate = new RestTemplate();

            ResponseEntity<Map> response =
                    restTemplate.postForEntity(
                            "http://localhost:11434/api/generate",
                            entity,
                            Map.class
                    );

            // 5️ CAPTURAR SOLO EL RESPONSE
            Map<String, Object> responseBody = response.getBody();
            //System.out.println("OLLAMA RESPONSE: " + responseBody);
            if (responseBody != null && responseBody.get("response") != null) {
                
            	String descripcion = responseBody.get("response").toString().trim();
                descripcion = descripcion.replaceAll("^\"|\"$", "");
            	
            	return ResponseEntity.ok(
            			Map.of("descripcion", descripcion)
            	    );
            }

            return ResponseEntity.badRequest().body(
            	    Map.of("descripcion", "No se pudo generar descripción.")
            	);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body(Map.of("descripcion", "Error al generar descripción con IA."));
        }
	}
	

	@Override
	public ResponseEntity<Map<String, Object>> generarDescripcionProductoOpenAI(ProductoIARequest request){
	

	    try {

	        String prompt = """
	            Eres un experto en marketing para ecommerce.

	            Genera una descripción atractiva y comercial del producto.

	            Producto: %s
	            Categoría: %s

	            Reglas:
	            - Máximo 20 palabras
	            - Enfocado en ventas
	            - Sin emojis
	        """.formatted(request.getTitulo(), request.getCategoria());

	        RestTemplate restTemplate = new RestTemplate();

	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.APPLICATION_JSON);
	        headers.setBearerAuth(openaiApiKey);

	        Map<String, Object> message = new HashMap<>();
	        message.put("role", "user");
	        message.put("content", prompt);

	        Map<String, Object> body = new HashMap<>();
	        body.put("model", "gpt-4o-mini");
	        body.put("messages", List.of(message));
	        body.put("temperature", 0.3);

	        HttpEntity<Map<String, Object>> entity =
	                new HttpEntity<>(body, headers);

	        ResponseEntity<Map> response = restTemplate.postForEntity(
	                "https://api.openai.com/v1/chat/completions",
	                entity,
	                Map.class
	        );

	        Map<String, Object> bodyResponse = response.getBody();

	        if (bodyResponse != null) {
	            List<Map<String, Object>> choices =
	                    (List<Map<String, Object>>) bodyResponse.get("choices");

	            if (choices != null && !choices.isEmpty()) {
	                Map<String, Object> msg =
	                        (Map<String, Object>) choices.get(0).get("message");

	                return ResponseEntity.ok(
	                    Map.of("descripcion", msg.get("content").toString().trim())
	                );
	            }
	        }

	        return ResponseEntity.badRequest().body(
	        	    Map.of("descripcion", "No se pudo generar descripción.")
	        	);

	    } catch (Exception e) {
	    	return ResponseEntity.internalServerError()
                    .body(Map.of("descripcion", "Error al generar descripción con OPENIA."));
	    }
	}

	@Override
	public ResponseEntity<Map<String, Object>> generarDiagnosticoEstrategico() {
		Map<String, Object> response = new HashMap<>();

	    try {

	        List<Object[]> tendenciaCategoria = dao.obtenerTendenciaPorCategoria(4);
	        List<Object[]> tendenciaMarca = dao.obtenerTendenciaPorMarca(4);
	        List<Object[]> concentracionMarca = dao.obtenerConcentracionMarca();
	        
	        List<Map<String, Object>> variacionCategoria = calcularVariacion(tendenciaCategoria, "categoria");
	        List<Map<String, Object>> variacionMarca = calcularVariacion(tendenciaMarca, "marca");

	        StringBuilder contexto = new StringBuilder();

	        contexto.append("Reporte estratégico de ventas (últimos 4 meses):\n\n");

	        contexto.append("Variación de ventas por categoría (ya calculada, mes inicial vs mes final):\n");
	        for (Map<String, Object> v : variacionCategoria) {
	            contexto.append("- ")
	                    .append(v.get("categoria"))
	                    .append(": ").append(v.get("mesInicial")).append(" (").append(v.get("montoInicial")).append(")")
	                    .append(" -> ").append(v.get("mesFinal")).append(" (").append(v.get("montoFinal")).append(")")
	                    .append(" = ").append(v.get("variacionPorcentual")).append("% de variación")
	                    .append(" [").append(v.get("cantidadMeses")).append(" meses con datos]")
	                    .append("\n");
	        }

	        contexto.append("\nVariación de ventas por marca (ya calculada, mes inicial vs mes final):\n");
	        for (Map<String, Object> v : variacionMarca) {
	            contexto.append("- ")
	                    .append(v.get("marca"))
	                    .append(": ").append(v.get("mesInicial")).append(" (").append(v.get("montoInicial")).append(")")
	                    .append(" -> ").append(v.get("mesFinal")).append(" (").append(v.get("montoFinal")).append(")")
	                    .append(" = ").append(v.get("variacionPorcentual")).append("% de variación")
	                    .append(" [").append(v.get("cantidadMeses")).append(" meses con datos]")
	                    .append("\n");
	        }

	        contexto.append("\nConcentración de ventas por marca (marca, monto, % participación):\n");
	        for (Object[] c : concentracionMarca) {
	            contexto.append("- ")
	                    .append(c[0]) // marca
	                    .append(" | monto: ").append(c[1])
	                    .append(" | participación: ").append(c[2]).append("%")
	                    .append("\n");
	        }

	        String prompt = """
	        	    Analiza el siguiente reporte estratégico de ventas de un ecommerce de tecnología
	        	    y responde SOLO con un JSON válido, sin texto extra, sin markdown, sin backticks.

	        	    FORMATO EXACTO:
	        	    {
	        	      "resumenEjecutivo": "Una frase ejecutiva de máx 20 palabras",
	        	      "categoriasEnCrecimiento": ["nombre categoria", "..."],
	        	      "categoriasEnCaida": ["nombre categoria", "..."],
	        	      "riesgoConcentracion": "Frase explicando si hay dependencia excesiva de alguna marca",
	        	      "recomendacionEstrategica": "Una recomendación de negocio a mediano plazo"
	        	    }

	        	    REGLAS OBLIGATORIAS (no las ignores, no calcules tú mismo, usa SOLO el valor de "% de variación" ya calculado en el reporte):
					- Cada línea del reporte ya trae el campo "% de variación" calculado. Úsalo EXACTAMENTE así:
					  - Si el número es POSITIVO (mayor a 0), esa categoría va en "categoriasEnCrecimiento".
					  - Si el número es NEGATIVO (menor a 0), esa categoría va en "categoriasEnCaida".
					  - Si un ítem tiene menos de 2 meses con datos, NO lo incluyas en ninguna lista (dato insuficiente).
					- Si no hay ninguna categoría que cumpla la condición para una lista, devuelve un array vacío [] para esa lista. NUNCA rellenes con strings vacíos ("") ni valores inventados.
					- "categoriasEnCrecimiento" y "categoriasEnCaida" deben contener ÚNICAMENTE nombres de la sección "Variación de ventas por categoría". NUNCA incluyas nombres de marca (Asus, Gigabyte, MSI, Kingston, etc.) en estas listas.
					- No inventar números, no recalcular, no usar conocimiento general del mercado, usar solo lo que está en el reporte.
					- Máx 3 categorías en cada lista de crecimiento/caída
					- Responde SOLO el JSON, nada más

	        	    Reporte:
	        	    """ + contexto.toString();

	        // =========================
	        // OPENAI REQUEST
	        // =========================

	        RestTemplate restTemplate = new RestTemplate();

	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.APPLICATION_JSON);
	        headers.setBearerAuth(openaiApiKey);

	        Map<String, Object> message = new HashMap<>();
	        message.put("role", "user");
	        message.put("content", prompt);

	        Map<String, Object> body = new HashMap<>();
	        body.put("model", "gpt-4o-mini");
	        body.put("messages", List.of(message));
	        body.put("temperature", 0.3);

	        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

	        ResponseEntity<Map> openaiResponse = restTemplate.postForEntity(
	                "https://api.openai.com/v1/chat/completions",
	                entity,
	                Map.class
	        );

	        Map<String, Object> bodyResponse = openaiResponse.getBody();

	        String analisisIA = "No se pudo generar análisis";

	        if (bodyResponse != null) {
	            List<Map<String, Object>> choices =
	                    (List<Map<String, Object>>) bodyResponse.get("choices");

	            if (choices != null && !choices.isEmpty()) {
	                Map<String, Object> msg =
	                        (Map<String, Object>) choices.get(0).get("message");

	                analisisIA = msg.get("content").toString().trim();
	            }
	        }

	        response.put("analisisIA", analisisIA);
	        response.put("tendenciaCategoria", tendenciaCategoria);
	        response.put("tendenciaMarca", tendenciaMarca);
	        response.put("concentracionMarca", concentracionMarca);
	        response.put("fecha", new Date());
	        response.put("status", HttpStatus.OK);

	        return ResponseEntity.ok(response);

	    } catch (Exception e) {

	        response.put("mensaje", "Error al generar diagnóstico estratégico");
	        response.put("error", e.getMessage());

	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	}
	
	private List<Map<String, Object>> calcularVariacion(List<Object[]> datos, String campoNombre) {

	    // Agrupar por nombre (categoria o marca)
	    Map<String, List<Object[]>> agrupado = new LinkedHashMap<>();
	    for (Object[] fila : datos) {
	        String nombre = fila[1].toString();
	        agrupado.computeIfAbsent(nombre, k -> new ArrayList<>()).add(fila);
	    }

	    List<Map<String, Object>> resultado = new ArrayList<>();

	    for (Map.Entry<String, List<Object[]>> entry : agrupado.entrySet()) {
	        List<Object[]> filas = entry.getValue();

	        // Ordenar por mes (formato "yyyy-MM" ya ordena bien como string)
	        filas.sort(Comparator.comparing(f -> f[2].toString()));

	        double montoInicial = ((Number) filas.get(0)[4]).doubleValue();
	        double montoFinal = ((Number) filas.get(filas.size() - 1)[4]).doubleValue();

	        double variacionPct;
	        if (montoInicial == 0) {
	            variacionPct = montoFinal > 0 ? 100.0 : 0.0;
	        } else {
	            variacionPct = ((montoFinal - montoInicial) / montoInicial) * 100.0;
	        }

	        Map<String, Object> item = new HashMap<>();
	        item.put(campoNombre, entry.getKey());
	        item.put("mesInicial", filas.get(0)[2]);
	        item.put("montoInicial", montoInicial);
	        item.put("mesFinal", filas.get(filas.size() - 1)[2]);
	        item.put("montoFinal", montoFinal);
	        item.put("variacionPorcentual", Math.round(variacionPct * 100.0) / 100.0);
	        item.put("cantidadMeses", filas.size());

	        resultado.add(item);
	    }

	    return resultado;
	}
	
	private Map<String, Object> buscarPreciosSerpApi(String nombreProducto, double precioPropio) {

	    Map<String, Object> resultado = new HashMap<>();
	    List<String> snippets = new ArrayList<>();
	    List<Double> preciosEncontrados = new ArrayList<>();

	    try {
	        RestTemplate restTemplate = new RestTemplate();

	        String query = nombreProducto.replace("GPU ", "") + " precio Perú";
	        String url = UriComponentsBuilder
	                .fromHttpUrl("https://serpapi.com/search.json")
	                .queryParam("engine", "google")
	                .queryParam("q", query)
	                .queryParam("location", "Peru")
	                .queryParam("google_domain", "google.com.pe")
	                .queryParam("gl", "pe")
	                .queryParam("hl", "es")
	                .queryParam("num", 5)
	                .queryParam("api_key", serpApiKey)
	                .toUriString();

	        ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
	        Map<String, Object> body = response.getBody();

	        if (body != null && body.containsKey("organic_results")) {
	            List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("organic_results");

	            int max = Math.min(items.size(), 3);
	            for (int i = 0; i < max; i++) {
	                Map<String, Object> item = items.get(i);
	                String titulo = (String) item.get("title");
	                String snippet = (String) item.get("snippet");

	                snippets.add(titulo + " | " + snippet);

	                // Extraer precios tipo "S/ 3,049.00" o "S/. 2,282" del snippet
	                preciosEncontrados.addAll(extraerPrecios(snippet));
	                preciosEncontrados.addAll(extraerPrecios(titulo));
	            }
	        }

	    } catch (Exception e) {
	        System.out.println("Error al buscar precio para " + nombreProducto + ": " + e.getMessage());
	    }

	    resultado.put("snippets", snippets);

	    if (!preciosEncontrados.isEmpty()) {
	        double min = Collections.min(preciosEncontrados);
	        double max = Collections.max(preciosEncontrados);

	        String situacion;
	        if (precioPropio < min) {
	            situacion = "MAS_BARATO";
	        } else if (precioPropio > max) {
	            situacion = "MAS_CARO";
	        } else {
	            situacion = "SIMILAR";
	        }

	        resultado.put("precioMinMercado", min);
	        resultado.put("precioMaxMercado", max);
	        resultado.put("situacion", situacion);
	    } else {
	        resultado.put("precioMinMercado", null);
	        resultado.put("precioMaxMercado", null);
	        resultado.put("situacion", "SIN_DATOS");
	    }

	    return resultado;
	}

	// Extrae números tipo "3,049.00" o "2282" de un texto con formato de precio peruano (S/.)
	private List<Double> extraerPrecios(String texto) {
	    List<Double> precios = new ArrayList<>();
	    if (texto == null) return precios;

	    Pattern pattern = Pattern.compile("S/\\.?\\s?([\\d,]+\\.?\\d*)");
	    Matcher matcher = pattern.matcher(texto);

	    while (matcher.find()) {
	        int inicioContexto = Math.max(0, matcher.start() - 20);
	        int finContexto = Math.min(texto.length(), matcher.end() + 20);

	        String contextoPrevio = texto.substring(inicioContexto, matcher.start()).toLowerCase();
	        String contextoPosterior = texto.substring(matcher.end(), finContexto).toLowerCase();

	        boolean esCuotaOEnvio = contextoPrevio.contains("cuota") 
	                || contextoPosterior.contains("cuota")
	                || contextoPrevio.contains("env") 
	                || contextoPosterior.contains("env"); // cubre "envío" y "envio"

	        if (esCuotaOEnvio) {
	            continue;
	        }

	        try {
	            String numero = matcher.group(1).replace(",", "");
	            double valor = Double.parseDouble(numero);
	            if (valor > 100 && valor < 20000) {
	                precios.add(valor);
	            }
	        } catch (NumberFormatException ignored) {}
	    }

	    return precios;
	}

	

	

}
