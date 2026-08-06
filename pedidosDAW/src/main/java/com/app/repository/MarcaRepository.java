package com.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.app.models.Marca;

@Repository
public interface MarcaRepository extends JpaRepository<Marca, Long>{

}
