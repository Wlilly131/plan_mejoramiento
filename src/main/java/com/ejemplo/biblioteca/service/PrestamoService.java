package com.ejemplo.biblioteca.service;

import com.ejemplo.biblioteca.dto.PrestamoRequest;
import com.ejemplo.biblioteca.dto.PrestamoResponse;
import com.ejemplo.biblioteca.exception.OperacionNoPermitidaException;
import com.ejemplo.biblioteca.exception.RecursoNoEncontradoException;
import com.ejemplo.biblioteca.model.Material;
import com.ejemplo.biblioteca.model.Prestamo;
import com.ejemplo.biblioteca.model.Socio;
import com.ejemplo.biblioteca.repository.MaterialRepository;
import com.ejemplo.biblioteca.repository.PrestamoRepository;
import com.ejemplo.biblioteca.repository.SocioRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas de negocio de los préstamos.
 * <ul>
 *   <li>Solo se presta material disponible.</li>
 *   <li>Un socio puede tener como máximo {@value #MAXIMO_PRESTAMOS_ACTIVOS} préstamos activos.</li>
 *   <li>La fecha límite y la multa dependen del tipo de material (polimorfismo).</li>
 *   <li>Un préstamo no se puede devolver dos veces.</li>
 * </ul>
 */
@Service
@Transactional
public class PrestamoService {

    public static final int MAXIMO_PRESTAMOS_ACTIVOS = 3;

    private final PrestamoRepository prestamoRepository;
    private final SocioRepository socioRepository;
    private final MaterialRepository materialRepository;
    private final Clock reloj;

    /** El reloj se inyecta para que las pruebas puedan fijar la fecha de "hoy". */
    public PrestamoService(PrestamoRepository prestamoRepository, SocioRepository socioRepository,
                           MaterialRepository materialRepository, Clock reloj) {
        this.prestamoRepository = prestamoRepository;
        this.socioRepository = socioRepository;
        this.materialRepository = materialRepository;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public List<PrestamoResponse> listar(boolean soloActivos) {
        List<Prestamo> prestamos = soloActivos
                ? prestamoRepository.findByFechaDevolucionIsNullOrderByFechaLimiteAsc()
                : prestamoRepository.findAll(Sort.by(Sort.Direction.DESC, "fechaPrestamo"));
        return aRespuestas(prestamos);
    }

    @Transactional(readOnly = true)
    public PrestamoResponse obtener(Long id) {
        return PrestamoResponse.desde(buscar(id), hoy());
    }

    @Transactional(readOnly = true)
    public List<PrestamoResponse> listarPorSocio(Long socioId) {
        if (!socioRepository.existsById(socioId)) {
            throw new RecursoNoEncontradoException("No existe un socio con id " + socioId);
        }
        return aRespuestas(prestamoRepository.findBySocioIdOrderByFechaPrestamoDesc(socioId));
    }

    public PrestamoResponse prestar(PrestamoRequest request) {
        Socio socio = socioRepository.findById(request.getSocioId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un socio con id " + request.getSocioId()));
        Material material = materialRepository.findById(request.getMaterialId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un material con id " + request.getMaterialId()));

        if (!material.isDisponible()) {
            throw new OperacionNoPermitidaException(
                    "El material '" + material.getTitulo() + "' no está disponible: ya está prestado");
        }
        if (socio.contarPrestamosActivos() >= MAXIMO_PRESTAMOS_ACTIVOS) {
            throw new OperacionNoPermitidaException(
                    "El socio " + socio.getNombre() + " ya tiene " + MAXIMO_PRESTAMOS_ACTIVOS
                            + " préstamos activos; debe devolver uno antes de pedir otro");
        }

        Prestamo prestamo = new Prestamo(socio, material, hoy());
        return PrestamoResponse.desde(prestamoRepository.save(prestamo), hoy());
    }

    public PrestamoResponse devolver(Long id) {
        Prestamo prestamo = buscar(id);
        if (!prestamo.estaActivo()) {
            throw new OperacionNoPermitidaException("El préstamo " + id + " ya fue devuelto");
        }
        prestamo.registrarDevolucion(hoy());
        return PrestamoResponse.desde(prestamo, hoy());
    }

    private Prestamo buscar(Long id) {
        return prestamoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un préstamo con id " + id));
    }

    private List<PrestamoResponse> aRespuestas(List<Prestamo> prestamos) {
        LocalDate hoy = hoy();
        return prestamos.stream().map(p -> PrestamoResponse.desde(p, hoy)).toList();
    }

    private LocalDate hoy() {
        return LocalDate.now(reloj);
    }
}
