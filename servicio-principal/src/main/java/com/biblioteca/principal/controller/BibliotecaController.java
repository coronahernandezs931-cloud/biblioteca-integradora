package com.biblioteca.principal.controller;

import com.biblioteca.principal.dto.AutorRequestDTO;
import com.biblioteca.principal.dto.AutorResponseDTO;
import com.biblioteca.principal.dto.LibroRequestDTO;
import com.biblioteca.principal.dto.LibroResponseDTO;
import com.biblioteca.principal.service.BibliotecaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BibliotecaController {

    private final BibliotecaService bibliotecaService;

    public BibliotecaController(BibliotecaService bibliotecaService) {
        this.bibliotecaService = bibliotecaService;
    }

    // GET publico: lista de todos los libros (incluye multaPorDia del servicio auxiliar)
    @GetMapping("/libros")
    public ResponseEntity<List<LibroResponseDTO>> listarLibros() {
        return ResponseEntity.ok(bibliotecaService.listarLibros());
    }

    // GET publico: libro por id (200 o 404 si no existe)
    @GetMapping("/libros/{id}")
    public ResponseEntity<LibroResponseDTO> obtenerLibro(@PathVariable Long id) {
        return ResponseEntity.ok(bibliotecaService.obtenerLibroPorId(id));
    }

    // GET publico: lista de autores con sus libros (relacion 1 a muchos)
    @GetMapping("/autores")
    public ResponseEntity<List<AutorResponseDTO>> listarAutores() {
        return ResponseEntity.ok(bibliotecaService.listarAutores());
    }

    // GET publico: libros de un autor especifico (200 o 404 si el autor no existe)
    @GetMapping("/autores/{id}/libros")
    public ResponseEntity<List<LibroResponseDTO>> listarLibrosDeAutor(@PathVariable Long id) {
        return ResponseEntity.ok(bibliotecaService.listarLibrosPorAutor(id));
    }

    // POST protegido con Basic Auth: crear libro (201 creado, 400 si faltan datos, 401 sin auth)
    @PostMapping("/libros")
    public ResponseEntity<LibroResponseDTO> crearLibro(@Valid @RequestBody LibroRequestDTO dto) {
        LibroResponseDTO creado = bibliotecaService.crearLibro(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // POST protegido con Basic Auth: crear autor (201 creado, 400 si falta nombre, 401 sin auth)
    @PostMapping("/autores")
    public ResponseEntity<AutorResponseDTO> crearAutor(@Valid @RequestBody AutorRequestDTO dto) {
        AutorResponseDTO creado = bibliotecaService.crearAutor(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }
}
