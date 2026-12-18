package com.ejemplo.biblioteca.controller;

import com.ejemplo.biblioteca.dto.PrestamoResponse;
import com.ejemplo.biblioteca.dto.SocioRequest;
import com.ejemplo.biblioteca.model.Socio;
import com.ejemplo.biblioteca.service.PrestamoService;
import com.ejemplo.biblioteca.service.SocioService;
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
@RequestMapping("/socios")
@Tag(name = "Socios", description = "CRUD de socios y consulta de sus préstamos")
public class SocioController {

    private final SocioService socioService;
    private final PrestamoService prestamoService;

    public SocioController(SocioService socioService, PrestamoService prestamoService) {
        this.socioService = socioService;
        this.prestamoService = prestamoService;
    }

    @GetMapping
    @Operation(summary = "Listar todos los socios")
    public List<Socio> listar() {
        return socioService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un socio por id")
    public ResponseEntity<Socio> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(socioService.buscarPorId(id));
    }

    @GetMapping("/{id}/prestamos")
    @Operation(summary = "Historial de préstamos de un socio")
    public List<PrestamoResponse> prestamos(@PathVariable Long id) {
        return prestamoService.listarPorSocio(id);
    }

    @PostMapping
    @Operation(summary = "Registrar un socio (409 si el documento ya existe)")
    public ResponseEntity<Socio> crear(@Valid @RequestBody SocioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(socioService.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un socio")
    public ResponseEntity<Socio> actualizar(@PathVariable Long id, @Valid @RequestBody SocioRequest request) {
        return ResponseEntity.ok(socioService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un socio (409 si tiene préstamos)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        socioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
