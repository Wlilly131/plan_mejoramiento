package com.ejemplo.biblioteca.repository;

import com.ejemplo.biblioteca.model.Prestamo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    /** Préstamos sin fecha de devolución, es decir, activos. */
    List<Prestamo> findByFechaDevolucionIsNullOrderByFechaLimiteAsc();

    List<Prestamo> findBySocioIdOrderByFechaPrestamoDesc(Long socioId);

    boolean existsByMaterialId(Long materialId);

    boolean existsBySocioId(Long socioId);
}
