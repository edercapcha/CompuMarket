package com.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.app.models.Producto;

@Repository
public interface InteligenciaRepository extends JpaRepository<Producto, Long>{
	
	@Query(value = "CALL usp_ia_productos_sin_ventas()", nativeQuery = true)
    List<Object[]> listarProductosSinVentas();
    
    @Query(value = "CALL usp_ia_productos_bajo_stock()", nativeQuery = true)
    List<Object[]> listarProductosBajoStock();
    
    @Query(value = "CALL usp_ia_productos_baja_rotacion()", nativeQuery = true)
    List<Object[]> listarProductosBajaRotacion();
    
    /* IA 2 */
    
    @Query(value = "CALL usp_tendencia_ventas_categoria(?1)", nativeQuery = true)
    List<Object[]> obtenerTendenciaPorCategoria(int mesesAtras);

    @Query(value = "CALL usp_tendencia_ventas_marca(?1)", nativeQuery = true)
    List<Object[]> obtenerTendenciaPorMarca(int mesesAtras);

    @Query(value = "CALL usp_concentracion_marca()", nativeQuery = true)
    List<Object[]> obtenerConcentracionMarca();
    
    
	
}
