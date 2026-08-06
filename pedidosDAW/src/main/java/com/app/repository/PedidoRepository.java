package com.app.repository;

import java.util.List;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.stereotype.Repository;

import com.app.models.Pedido;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
	

    
    @Query(value = "call usp_listaPedidos()", nativeQuery = true)
    List<Object[]> listarPedidosUSP();
    
    @Query(value = "call usp_historialPedidosPorUsuario(:id)", nativeQuery = true)
    List<Object[]> listarHistorialPedidosUsuarioUSP(@Param("id") Long id);
    
    @Modifying
    @Query(value = "UPDATE pedido SET estado = :estado WHERE id_pedido = :id", nativeQuery = true)
    void actualizarEstado(@Param("id") Long id, @Param("estado") String estado);
    
    @Query(value = "CALL usp_obtenerComprobante(:idPedido)", nativeQuery = true)
    List<Object[]> obtenerComprobante(@Param("idPedido") Long idPedido);
}