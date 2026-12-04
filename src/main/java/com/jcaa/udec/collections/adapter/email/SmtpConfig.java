package com.jcaa.udec.collections.adapter.email;

import com.jcaa.udec.collections.adapter.config.ConfiguracionApp;
import com.jcaa.udec.collections.domain.core.exception.EmailSenderException;

public record SmtpConfig(String host, int puerto, String usuario, String clave, String remitente) {

    public static SmtpConfig desdeConfiguracion() {
        String host = requerido("smtp.host");
        String puertoTexto = requerido("smtp.port");
        int puerto;
        try {
            puerto = Integer.parseInt(puertoTexto);
        } catch (NumberFormatException excepcion) {
            throw new EmailSenderException("El parametro smtp.port debe ser un numero entero.");
        }
        return new SmtpConfig(host, puerto, requerido("smtp.user"), requerido("smtp.password"),
                requerido("mail.from"));
    }

    private static String requerido(String clave) {
        String valor = ConfiguracionApp.obtener(clave);
        if (valor == null || valor.equals("PENDIENTE")) {
            throw new EmailSenderException("Falta configurar '" + clave
                    + "' en config.local.properties o en la variable de entorno "
                    + clave.toUpperCase().replace('.', '_') + ".");
        }
        return valor;
    }
}