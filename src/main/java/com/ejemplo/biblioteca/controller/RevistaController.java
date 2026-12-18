package com.ejemplo.biblioteca.controller;

import com.ejemplo.biblioteca.dto.RevistaRequest;
import com.ejemplo.biblioteca.model.Revista;
import com.ejemplo.biblioteca.service.RevistaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/revistas")
@Tag(name = "Revistas", description = "CRUD de revistas")
public class RevistaController {

    private final RevistaService revistaService;

    public RevistaController(RevistaService revistaService) {
        this.revistaService = revistaService;
    }

    @GetMapping
    @Operation(summary = "Listar todas las revistas")
    public List<Revista> listar() {
        return revistaService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una revista por id")
    public ResponseEntity<Revista> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(revistaService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear una revista")
    public ResponseEntity<Revista> crear(@Valid @RequestBody RevistaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(revistaService.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar una revista")
    public ResponseEntity<Revista> actualizar(@PathVariable Long id, @Valid @RequestBody RevistaRequest request) {
        return ResponseEntity.ok(revistaService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una revista")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        revistaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
