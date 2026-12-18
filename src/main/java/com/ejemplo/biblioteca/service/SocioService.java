package com.ejemplo.biblioteca.service;

import com.ejemplo.biblioteca.dto.SocioRequest;
import com.ejemplo.biblioteca.exception.OperacionNoPermitidaException;
import com.ejemplo.biblioteca.exception.RecursoDuplicadoException;
import com.ejemplo.biblioteca.exception.RecursoNoEncontradoException;
import com.ejemplo.biblioteca.model.Socio;
import com.ejemplo.biblioteca.repository.PrestamoRepository;
import com.ejemplo.biblioteca.repository.SocioRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reglas de negocio de los socios. */
@Service
@Transactional
public class SocioService {

    private final SocioRepository socioRepository;
    private final PrestamoRepository prestamoRepository;

    public SocioService(SocioRepository socioRepository, PrestamoRepository prestamoRepository) {
        this.socioRepository = socioRepository;
        this.prestamoRepository = prestamoRepository;
    }

    @Transactional(readOnly = true)
    public List<Socio> listar() {
        return socioRepository.findAll(Sort.by("nombre"));
    }

    @Transactional(readOnly = true)
    public Socio buscarPorId(Long id) {
        return socioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un socio con id " + id));
    }

    /** Regla: el documento de identidad no se puede repetir. */
    public Socio crear(SocioRequest request) {
        String documento = request.getDocumento().trim();
        if (socioRepository.existsByDocumento(documento)) {
            throw new RecursoDuplicadoException("Ya existe un socio con documento " + documento);
        }
        return socioRepository.save(new Socio(request.getNombre(), documento, request.getCorreo()));
    }

    public Socio actualizar(Long id, SocioRequest request) {
        Socio socio = buscarPorId(id);
        String documento = request.getDocumento().trim();
        if (socioRepository.existsByDocumentoAndIdNot(documento, id)) {
            throw new RecursoDuplicadoException("Ya existe otro socio con documento " + documento);
        }
        socio.setNombre(request.getNombre());
        socio.setDocumento(documento);
        socio.setCorreo(request.getCorreo());
        return socioRepository.save(socio);
    }

    /** Regla: no se elimina un socio con préstamos registrados. */
    public void eliminar(Long id) {
        Socio socio = buscarPorId(id);
        if (prestamoRepository.existsBySocioId(id)) {
            throw new OperacionNoPermitidaException(
                    "No se puede eliminar el socio " + id + " porque tiene préstamos registrados");
        }
        socioRepository.delete(socio);
    }
}
