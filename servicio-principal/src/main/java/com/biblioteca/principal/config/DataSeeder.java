package com.biblioteca.principal.config;

import com.biblioteca.principal.model.Autor;
import com.biblioteca.principal.model.Libro;
import com.biblioteca.principal.repository.AutorRepository;
import com.biblioteca.principal.repository.LibroRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataSeeder {

    // Carga datos iniciales en MySQL solo la primera vez que la base de datos esta vacia.
    @Bean
    CommandLineRunner inicializarDatos(AutorRepository autorRepository, LibroRepository libroRepository) {
        return args -> {
            if (autorRepository.count() == 0) {
                Autor gabo = autorRepository.save(new Autor("Gabriel Garcia Marquez", "Colombia"));
                Autor allende = autorRepository.save(new Autor("Isabel Allende", "Chile"));
                Autor rulfo = autorRepository.save(new Autor("Juan Rulfo", "Mexico"));

                libroRepository.saveAll(List.of(
                        new Libro("Cien anos de soledad", "LITERATURA", 1967, gabo),
                        new Libro("El amor en los tiempos del colera", "GENERAL", 1985, gabo),
                        new Libro("La casa de los espiritus", "NOVEDADES", 1982, allende),
                        new Libro("Pedro Paramo", "REFERENCIA", 1955, rulfo)
                ));
            }
        };
    }
}
