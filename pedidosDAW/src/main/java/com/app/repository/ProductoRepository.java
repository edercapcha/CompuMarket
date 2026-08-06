package com.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.app.models.Producto;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
	
	@Query(value = "call usp_listarProductos()", nativeQuery = true)
    List<Object[]> listarProductosUSP();
    
    // Consulta nativa para contar productos por categoría
    @Query(value = "SELECT count(*) FROM producto WHERE id_categoria = :categoriaId", nativeQuery = true)
    Long contarProductosPorCategoria(@Param("categoriaId") Long categoriaId);
    
    // Consulta nativa para contar productos por marca
    @Query(value = "SELECT count(*) FROM producto WHERE id_marca = :marcaId", nativeQuery = true)
    Long contarProductosPorMarca(@Param("marcaId") Long marcaId);
    
    // Consulta nativa para contar productos por proveedor
    @Query(value = "SELECT count(*) FROM producto WHERE id_proveedor = :proveedorId", nativeQuery = true)
    Long contarProductosPorProveedor(@Param("proveedorId") Long proveedorId);
	
    // Consulta para crear otro tipo de busqueda
    //List<Productos> findAllByEnable(String enable);
    
    //Es solo para ejemplo de llamar al campo de la tabla (ejemplo de otra app)
    //List<Estudiante> findAllByVisible(String visible);
    
    //SELECT count(*) FROM producto WHERE id_categoria = 4
    List<Producto> findAllByIdCategoria(Integer id);
    
    
    

}
