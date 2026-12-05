package com.biblioteca.principal.service;

import com.biblioteca.principal.dto.AutorRequestDTO;
import com.biblioteca.principal.dto.AutorResponseDTO;
import com.biblioteca.principal.dto.LibroRequestDTO;
import com.biblioteca.principal.dto.LibroResponseDTO;
import com.biblioteca.principal.model.Autor;
import com.biblioteca.principal.model.Libro;
import com.biblioteca.principal.repository.AutorRepository;
import com.biblioteca.principal.repository.LibroRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class BibliotecaService {

    private static final Logger log = LoggerFactory.getLogger(BibliotecaService.class);

    private final AutorRepository autorRepository;
    private final LibroRepository libroRepository;
    private final RestTemplate restTemplate;

    @Value("${AUX_URL:}")
    private String auxUrl;

    public BibliotecaService(AutorRepository autorRepository,
                             LibroRepository libroRepository,
                             RestTemplate restTemplate) {
        this.autorRepository = autorRepository;
        this.libroRepository = libroRepository;
        this.restTemplate = restTemplate;
    }

    @Transactional(readOnly = true)
    public List<LibroResponseDTO> listarLibros() {
        return libroRepository.findAll()
                .stream()
                .map(this::toLibroDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public LibroResponseDTO obtenerLibroPorId(Long id) {
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe un libro con el id " + id));
        return toLibroDTO(libro);
    }

    @Transactional(readOnly = true)
    public List<AutorResponseDTO> listarAutores() {
        return autorRepository.findAll()
                .stream()
                .map(this::toAutorDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LibroResponseDTO> listarLibrosPorAutor(Long autorId) {
        if (!autorRepository.existsById(autorId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "No existe un autor con el id " + autorId);
        }
        return libroRepository.findByAutorId(autorId)
                .stream()
                .map(this::toLibroDTO)
                .toList();
    }

    @Transactional
    public LibroResponseDTO crearLibro(LibroRequestDTO dto) {
        Autor autor = autorRepository.findById(dto.getAutorId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe un autor con el id " + dto.getAutorId()));

        Libro libro = new Libro(
                dto.getTitulo().trim(),
                dto.getSeccion().trim().toUpperCase(Locale.ROOT),
                dto.getAnioPublicacion(),
                autor
        );
        Libro guardado = libroRepository.save(libro);
        return toLibroDTO(guardado);
    }

    @Transactional
    public AutorResponseDTO crearAutor(AutorRequestDTO dto) {
        Autor autor = new Autor(
                dto.getNombre().trim(),
                dto.getNacionalidad() != null ? dto.getNacionalidad().trim() : null
        );
        Autor guardado = autorRepository.save(autor);
        return toAutorDTO(guardado);
    }

    // Consulta la multa por dia al servicio auxiliar por HTTP.
    // Si el auxiliar esta caido o falla, devuelve null y el principal sigue respondiendo.
    @SuppressWarnings("unchecked")
    private Double consultarMultaPorDia(String seccion) {
        if (auxUrl == null || auxUrl.isBlank()) {
            return null;
        }
        try {
            String base = auxUrl.endsWith("/") ? auxUrl.substring(0, auxUrl.length() - 1) : auxUrl;
            String url = UriComponentsBuilder.fromHttpUrl(base + "/api/multas")
                    .queryParam("seccion", seccion)
                    .queryParam("dias", 1)
                    .toUriString();

            Map<String, Object> respuesta = restTemplate.getForObject(url, Map.class);
            if (respuesta != null && respuesta.get("multaPorDia") instanceof Number numero) {
                return numero.doubleValue();
            }
        } catch (Exception e) {
            log.warn("No se pudo consultar el servicio auxiliar de multas ({}): {}", auxUrl, e.getMessage());
        }
        return null;
    }

    private LibroResponseDTO toLibroDTO(Libro libro) {
        Double multaPorDia = consultarMultaPorDia(libro.getSeccion());
        return new LibroResponseDTO(
                libro.getId(),
                libro.getTitulo(),
                libro.getSeccion(),
                libro.getAnioPublicacion(),
                libro.getAutor().getId(),
                libro.getAutor().getNombre(),
                multaPorDia
        );
    }

    private AutorResponseDTO toAutorDTO(Autor autor) {
        List<LibroResponseDTO> libros = autor.getLibros()
                .stream()
                .map(this::toLibroDTO)
                .toList();
        return new AutorResponseDTO(
                autor.getId(),
                autor.getNombre(),
                autor.getNacionalidad(),
                libros
        );
    }
}
