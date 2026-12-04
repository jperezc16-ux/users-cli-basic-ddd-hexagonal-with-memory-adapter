package com.jcaa.udec.collections.adapter.export;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

final class NombresArchivo {
    private static final DateTimeFormatter MARCA = DateTimeFormatter.ofPattern("yyyy-MM-dd_HHmmss");

    private NombresArchivo() {
    }

    static String para(String nombreConsulta, String extension) {
        String limpio = Normalizer.normalize(nombreConsulta, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        return limpio + "_" + LocalDateTime.now().format(MARCA) + "." + extension;
    }
}