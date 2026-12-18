package com.ejemplo.biblioteca.controller;

import com.ejemplo.biblioteca.dto.LibroRequest;
import com.ejemplo.biblioteca.model.Libro;
import com.ejemplo.biblioteca.service.LibroService;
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

/**
 * Controlador delgado: recibe la petición, delega en el servicio y responde con el código HTTP.
 * No contiene reglas de negocio ni accede a los datos directamente.
 */
@RestController
@RequestMapping("/libros")
@Tag(name = "Libros", description = "CRUD de libros")
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    @GetMapping
    @Operation(summary = "Listar todos los libros")
    public List<Libro> listar() {
        return libroService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un libro por id (404 si no existe)")
    public ResponseEntity<Libro> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(libroService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear un libro (201; 400 si los datos no son válidos; 409 si el ISBN existe)")
    public ResponseEntity<Libro> crear(@Valid @RequestBody LibroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(libroService.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un libro (200; 400, 404 o 409 según el caso)")
    public ResponseEntity<Libro> actualizar(@PathVariable Long id, @Valid @RequestBody LibroRequest request) {
        return ResponseEntity.ok(libroService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un libro (204; 404 si no existe; 409 si tiene préstamos)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        libroService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
