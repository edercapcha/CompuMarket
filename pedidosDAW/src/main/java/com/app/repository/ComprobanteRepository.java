package com.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.app.models.Comprobante;

@Repository
public interface ComprobanteRepository extends JpaRepository<Comprobante, Long>{

}
