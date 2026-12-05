package com.biblioteca.multas.service;

import com.biblioteca.multas.dto.MultaResponse;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@Service
public class MultaService {

    // Tarifas de multa por dia (en pesos MXN) segun la seccion del libro.
    private static final double TARIFA_DEFAULT = 10.0;
    private static final Map<String, Double> TARIFAS;

    static {
        Map<String, Double> mapa = new LinkedHashMap<>();
        mapa.put("INFANTIL", 5.0);
        mapa.put("GENERAL", 10.0);
        mapa.put("LITERATURA", 12.0);
        mapa.put("CIENCIA", 15.0);
        mapa.put("NOVEDADES", 20.0);
        mapa.put("REFERENCIA", 25.0);
        TARIFAS = Collections.unmodifiableMap(mapa);
    }

    public MultaResponse calcularMulta(String seccion, int diasAtraso) {
        String seccionNormalizada = (seccion == null || seccion.isBlank())
                ? "GENERAL"
                : seccion.trim().toUpperCase(Locale.ROOT);

        int diasValidos = Math.max(0, diasAtraso);
        double multaPorDia = TARIFAS.getOrDefault(seccionNormalizada, TARIFA_DEFAULT);
        double multaTotal = multaPorDia * diasValidos;

        return new MultaResponse(seccionNormalizada, diasValidos, multaPorDia, multaTotal);
    }

    public Map<String, Double> obtenerTarifas() {
        return TARIFAS;
    }
}
