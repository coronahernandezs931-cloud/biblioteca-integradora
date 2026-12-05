package com.biblioteca.principal.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

public class LibroResponseDTO {

    private Long id;
    private String titulo;
    private String seccion;
    private Integer anioPublicacion;
    private Long autorId;
    private String autorNombre;

    // Si el servicio auxiliar no responde, este campo queda null y se omite del JSON.
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Double multaPorDia;

    public LibroResponseDTO(Long id, String titulo, String seccion, Integer anioPublicacion,
                            Long autorId, String autorNombre, Double multaPorDia) {
        this.id = id;
        this.titulo = titulo;
        this.seccion = seccion;
        this.anioPublicacion = anioPublicacion;
        this.autorId = autorId;
        this.autorNombre = autorNombre;
        this.multaPorDia = multaPorDia;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getSeccion() {
        return seccion;
    }

    public Integer getAnioPublicacion() {
        return anioPublicacion;
    }

    public Long getAutorId() {
        return autorId;
    }

    public String getAutorNombre() {
        return autorNombre;
    }

    public Double getMultaPorDia() {
        return multaPorDia;
    }
}
