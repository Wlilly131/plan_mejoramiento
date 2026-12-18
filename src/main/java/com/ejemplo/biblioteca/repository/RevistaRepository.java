package com.ejemplo.biblioteca.repository;

import com.ejemplo.biblioteca.model.Revista;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RevistaRepository extends JpaRepository<Revista, Long> {
}
