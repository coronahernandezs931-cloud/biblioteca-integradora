package com.biblioteca.principal.dto;

import java.util.List;

public class AutorResponseDTO {

    private Long id;
    private String nombre;
    private String nacionalidad;
    private List<LibroResponseDTO> libros;

    public AutorResponseDTO(Long id, String nombre, String nacionalidad, List<LibroResponseDTO> libros) {
        this.id = id;
        this.nombre = nombre;
        this.nacionalidad = nacionalidad;
        this.libros = libros;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getNacionalidad() {
        return nacionalidad;
    }

    public List<LibroResponseDTO> getLibros() {
        return libros;
    }
}
