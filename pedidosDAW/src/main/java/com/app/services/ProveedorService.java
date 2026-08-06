package com.app.services;

import java.util.Map;

import org.springframework.http.ResponseEntity;

import com.app.models.Proveedor;

public interface ProveedorService {
	
	public ResponseEntity<Map<String, Object>> listaProveedores();
    public ResponseEntity<Map<String, Object>> listaProveedorPorId(Long id);
    public ResponseEntity<Map<String, Object>> agregaProveedor(Proveedor proveedor);
    public ResponseEntity<Map<String, Object>> actualizaProveedor(Proveedor proveedor, Long id);
    public ResponseEntity<Map<String, Object>> eliminarProveedor(Long id);
	
}
