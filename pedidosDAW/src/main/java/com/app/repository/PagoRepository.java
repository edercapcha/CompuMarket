package com.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.app.models.Pago;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long>{

}
