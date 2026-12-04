package com.jcaa.udec.collections.adapter.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ConfiguracionApp {
    private static final String ARCHIVO = "config.local.properties";
    private static final Properties PROPIEDADES = cargar();

    private ConfiguracionApp() {
    }

    public static String obtener(String clave) {
        String variable = System.getenv(clave.toUpperCase().replace('.', '_'));
        if (variable != null && !variable.isBlank()) {
            return variable.trim();
        }
        String valor = PROPIEDADES.getProperty(clave);
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }

    private static Properties cargar() {
        Properties propiedades = new Properties();
        Path ruta = Path.of(ARCHIVO);
        if (Files.exists(ruta)) {
            try (InputStream entrada = Files.newInputStream(ruta)) {
                propiedades.load(entrada);
            } catch (IOException excepcion) {
                System.out.println("No se pudo leer " + ARCHIVO + ": " + excepcion.getMessage());
            }
        }
        return propiedades;
    }
}