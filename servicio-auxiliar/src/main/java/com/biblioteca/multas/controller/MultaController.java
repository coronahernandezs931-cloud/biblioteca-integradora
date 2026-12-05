package com.biblioteca.multas.controller;

import com.biblioteca.multas.dto.MultaResponse;
import com.biblioteca.multas.service.MultaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/multas")
public class MultaController {

    private final MultaService multaService;

    public MultaController(MultaService multaService) {
        this.multaService = multaService;
    }

    // Endpoint 1: calcula la multa por dia y total segun seccion y dias de atraso.
    // Ejemplo: GET /api/multas?seccion=NOVEDADES&dias=3
    @GetMapping
    public ResponseEntity<?> calcular(
            @RequestParam(defaultValue = "GENERAL") String seccion,
            @RequestParam(defaultValue = "1") int dias) {
        if (dias < 0) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Los dias de atraso no pueden ser negativos"
            ));
        }
        return ResponseEntity.ok(multaService.calcularMulta(seccion, dias));
    }

    // Endpoint 2: devuelve el catalogo de tarifas por seccion.
    @GetMapping("/tarifas")
    public ResponseEntity<Map<String, Double>> listarTarifas() {
        return ResponseEntity.ok(multaService.obtenerTarifas());
    }
}
