package com.ejemplo.biblioteca.controller;

import com.ejemplo.biblioteca.model.Material;
import com.ejemplo.biblioteca.service.MaterialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Consulta del catálogo completo. Devuelve una lista de Material en la que cada elemento
 * muestra sus propios datos y reglas (tipo, días de préstamo, multa): polimorfismo en el JSON.
 */
@RestController
@RequestMapping("/materiales")
@Tag(name = "Catálogo", description = "Consulta polimórfica de todo el material (libros y revistas)")
public class MaterialController {

    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @GetMapping
    @Operation(summary = "Listar todo el material")
    public List<Material> listar() {
        return materialService.listar();
    }

    @GetMapping("/disponibles")
    @Operation(summary = "Listar el material disponible para préstamo")
    public List<Material> disponibles() {
        return materialService.listarDisponibles();
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar material cuyo título contenga un texto (sin distinguir mayúsculas)")
    public List<Material> buscar(@RequestParam String titulo) {
        return materialService.buscarPorTitulo(titulo);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un material por id")
    public ResponseEntity<Material> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(materialService.buscarPorId(id));
    }
}
