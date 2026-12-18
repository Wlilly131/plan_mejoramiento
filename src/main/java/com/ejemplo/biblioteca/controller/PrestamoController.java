package com.ejemplo.biblioteca.controller;

import com.ejemplo.biblioteca.dto.PrestamoRequest;
import com.ejemplo.biblioteca.dto.PrestamoResponse;
import com.ejemplo.biblioteca.service.PrestamoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/prestamos")
@Tag(name = "Préstamos", description = "Registrar préstamos y devoluciones con cálculo de multa")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @GetMapping
    @Operation(summary = "Listar préstamos (activos=true para ver solo los no devueltos)")
    public List<PrestamoResponse> listar(@RequestParam(defaultValue = "false") boolean activos) {
        return prestamoService.listar(activos);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un préstamo por id")
    public ResponseEntity<PrestamoResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(prestamoService.obtener(id));
    }

    @PostMapping
    @Operation(summary = "Prestar un material a un socio (409 si no está disponible o el socio llegó al límite)")
    public ResponseEntity<PrestamoResponse> prestar(@Valid @RequestBody PrestamoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(prestamoService.prestar(request));
    }

    @PutMapping("/{id}/devolucion")
    @Operation(summary = "Registrar la devolución y calcular la multa (409 si ya fue devuelto)")
    public ResponseEntity<PrestamoResponse> devolver(@PathVariable Long id) {
        return ResponseEntity.ok(prestamoService.devolver(id));
    }
}
