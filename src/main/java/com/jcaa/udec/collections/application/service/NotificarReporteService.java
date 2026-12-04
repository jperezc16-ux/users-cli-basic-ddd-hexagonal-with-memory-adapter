package com.jcaa.udec.collections.application.service;

import com.jcaa.udec.collections.application.service.ports.in.NotificarReporteUseCase;
import com.jcaa.udec.collections.domain.core.exception.EmailSenderException;
import com.jcaa.udec.collections.domain.core.model.EmailDestinationModel;
import com.jcaa.udec.collections.domain.port.out.EmailSenderPort;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class NotificarReporteService implements NotificarReporteUseCase {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final EmailSenderPort puerto;
    private final String destinatario;

    public NotificarReporteService(EmailSenderPort puerto, String destinatario) {
        this.puerto = puerto;
        this.destinatario = destinatario;
    }

    @Override
    public String notificar(String nombreConsulta, String formato, int cantidadRegistros) {
        if (destinatario == null || destinatario.isBlank() || destinatario.equals("PENDIENTE")) {
            throw new EmailSenderException(
                    "Falta configurar 'mail.to' en config.local.properties o en la variable MAIL_TO.");
        }
        String asunto = "Reporte generado: " + nombreConsulta;
        String cuerpo = "Se genero un reporte del campeonato de futbol.\n\n"
                + "Consulta: " + nombreConsulta + "\n"
                + "Fecha: " + LocalDateTime.now().format(FECHA) + "\n"
                + "Formato: " + formato + "\n"
                + "Cantidad de registros: " + cantidadRegistros + "\n";
        puerto.enviar(new EmailDestinationModel(destinatario, asunto, cuerpo));
        return destinatario;
    }
}