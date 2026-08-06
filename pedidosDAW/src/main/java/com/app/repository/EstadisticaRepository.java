package com.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.app.models.Producto;

@Repository
public interface EstadisticaRepository extends JpaRepository<Producto, Long>{
	
	@Query(value = "call usp_top10ProductosMasVendidos()", nativeQuery = true)
    List<Object[]> listarTop10ProductosMasVendidos();//c
    
    @Query(value = "CALL usp_top10ProductosMasVendidosMesAnio(:mes, :anio)", nativeQuery = true)
    List<Object[]> listarTop10ProductosMasVendidosMesAnio(@Param("mes") int mes, @Param("anio") int anio);

    @Query(value = "call usp_top10CategoriasMasVendidas()", nativeQuery = true)
    List<Object[]> listarTop10CategoriasMasVendidas();
    
    @Query(value = "CALL usp_top10CategoriasMasVendidasMesAnio(:mes, :anio)", nativeQuery = true)
    List<Object[]> listarTop10CategoriasMasVendidasMesAnio(@Param("mes") int mes, @Param("anio") int anio);
    
    @Query(value = "call usp_porcentajeVentasPorCategoria()", nativeQuery = true)
    List<Object[]> listarPorcentajeVentasPorCategoria();
    
    @Query(value = "CALL usp_porcentajeVentasPorCategoriaMesAnio(:mes, :anio)", nativeQuery = true)
    List<Object[]> listarPorcentajeVentasPorCategoriaMesAnio(@Param("mes") int mes, @Param("anio") int anio);
    
    @Query(value = "CALL usp_top10UsuariosCompradores(:mes, :anio)", nativeQuery = true)
    List<Object[]> getTop10UsuariosCompradores(@Param("mes") int mes, @Param("anio") int anio);
    
    /*@Query(value = "call usp_TotalPedidos()", nativeQuery = true)
    List<Object[]> listarTotalPedidos();*/
    
    @Query(value = "call usp_TotalPedidos()", nativeQuery = true)
    Double obtenerTotalPedidosRepo();
    
    /*@Query(value = "CALL usp_TotalPedidosMesAnio(:mes, :anio)", nativeQuery = true)
    List<Object[]> listarTotalPedidosMesAnio(@Param("mes") int mes, @Param("anio") int anio);*/
    
    @Query(value = "CALL usp_TotalPedidosMesAnio(:mes, :anio)", nativeQuery = true)
    Double obtenerTotalPedidosMesAnioRepo(@Param("mes") int mes, @Param("anio") int anio);
    
    //listar meses
    @Query(value = "SELECT DISTINCT YEAR(fecha) AS anio FROM pedido ORDER BY anio DESC", nativeQuery = true)
    List<Integer> listarAniosDisponibles();
    
    //listar meses por años
    @Query(value = """
    	    SELECT DISTINCT MONTH(fecha) AS mes
    	    FROM pedido
    	    WHERE YEAR(fecha) = :anio
    	    ORDER BY mes
    	    """, nativeQuery = true)
    	List<Integer> listarMesesPorAnio(@Param("anio") int anio);

    /**********************************************************************/
    // Total Costo
    @Query(value = "CALL usp_TotalCosto()", nativeQuery = true)
    Double obtenerTotalCostoRepo();

    @Query(value = "CALL usp_TotalCostoMesAnio(:mes, :anio)", nativeQuery = true)
    Double obtenerTotalCostoMesAnioRepo(@Param("mes") int mes, @Param("anio") int anio);

    // Ganancia
    @Query(value = "CALL usp_GananciaTotal()", nativeQuery = true)
    List<Object[]> obtenerGananciaRepo();

    @Query(value = "CALL usp_GananciaTotalMesAnio(:mes, :anio)", nativeQuery = true)
    List<Object[]> obtenerGananciaMesAnioRepo(@Param("mes") int mes, @Param("anio") int anio);
    
    
    
	
}
