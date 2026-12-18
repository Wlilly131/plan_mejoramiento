package com.ejemplo.biblioteca.service;

import com.ejemplo.biblioteca.exception.RecursoNoEncontradoException;
import com.ejemplo.biblioteca.model.Material;
import com.ejemplo.biblioteca.repository.MaterialRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consultas sobre todo el catálogo. Trabaja con el tipo general Material:
 * cada elemento de la lista es en realidad un Libro o una Revista (polimorfismo).
 */
@Service
@Transactional(readOnly = true)
public class MaterialService {

    private final MaterialRepository materialRepository;

    public MaterialService(MaterialRepository materialRepository) {
        this.materialRepository = materialRepository;
    }

    public List<Material> listar() {
        return materialRepository.findAll(Sort.by("titulo"));
    }

    public List<Material> listarDisponibles() {
        return materialRepository.findByDisponibleTrueOrderByTituloAsc();
    }

    public List<Material> buscarPorTitulo(String texto) {
        return materialRepository.findByTituloContainingIgnoreCaseOrderByTituloAsc(texto.trim());
    }

    public Material buscarPorId(Long id) {
        return materialRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un material con id " + id));
    }
}
