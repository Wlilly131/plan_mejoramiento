package com.ejemplo.biblioteca.service;

import com.ejemplo.biblioteca.dto.RevistaRequest;
import com.ejemplo.biblioteca.exception.OperacionNoPermitidaException;
import com.ejemplo.biblioteca.exception.RecursoNoEncontradoException;
import com.ejemplo.biblioteca.model.Revista;
import com.ejemplo.biblioteca.repository.PrestamoRepository;
import com.ejemplo.biblioteca.repository.RevistaRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reglas de negocio de las revistas. */
@Service
@Transactional
public class RevistaService {

    private final RevistaRepository revistaRepository;
    private final PrestamoRepository prestamoRepository;

    public RevistaService(RevistaRepository revistaRepository, PrestamoRepository prestamoRepository) {
        this.revistaRepository = revistaRepository;
        this.prestamoRepository = prestamoRepository;
    }

    @Transactional(readOnly = true)
    public List<Revista> listar() {
        return revistaRepository.findAll(Sort.by("titulo"));
    }

    @Transactional(readOnly = true)
    public Revista buscarPorId(Long id) {
        return revistaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe una revista con id " + id));
    }

    public Revista crear(RevistaRequest request) {
        Revista revista = new Revista(request.getTitulo(), request.getAnioPublicacion(), request.getNumeroEdicion());
        return revistaRepository.save(revista);
    }

    public Revista actualizar(Long id, RevistaRequest request) {
        Revista revista = buscarPorId(id);
        revista.setTitulo(request.getTitulo());
        revista.setAnioPublicacion(request.getAnioPublicacion());
        revista.setNumeroEdicion(request.getNumeroEdicion());
        return revistaRepository.save(revista);
    }

    public void eliminar(Long id) {
        Revista revista = buscarPorId(id);
        if (prestamoRepository.existsByMaterialId(id)) {
            throw new OperacionNoPermitidaException(
                    "No se puede eliminar la revista " + id + " porque tiene préstamos registrados");
        }
        revistaRepository.delete(revista);
    }
}
