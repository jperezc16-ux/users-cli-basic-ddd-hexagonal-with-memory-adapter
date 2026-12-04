package com.jcaa.udec.collections.adapter.email;

import com.jcaa.udec.collections.domain.core.exception.EmailSenderException;
import com.jcaa.udec.collections.domain.core.model.EmailDestinationModel;
import com.jcaa.udec.collections.domain.port.out.EmailSenderPort;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

public class JavaMailEmailSenderAdapter implements EmailSenderPort {

    private static final String ESPERA_MILISEGUNDOS = "10000";

    @Override
    public void enviar(EmailDestinationModel correo) {
        SmtpConfig config = SmtpConfig.desdeConfiguracion();
        Properties propiedades = new Properties();
        propiedades.put("mail.smtp.host", config.host());
        propiedades.put("mail.smtp.port", String.valueOf(config.puerto()));
        propiedades.put("mail.smtp.auth", "true");
        propiedades.put("mail.smtp.starttls.enable", "true");
        propiedades.put("mail.smtp.starttls.required", "true");
        propiedades.put("mail.smtp.ssl.protocols", "TLSv1.2");
        propiedades.put("mail.smtp.connectiontimeout", ESPERA_MILISEGUNDOS);
        propiedades.put("mail.smtp.timeout", ESPERA_MILISEGUNDOS);
        propiedades.put("mail.smtp.writetimeout", ESPERA_MILISEGUNDOS);

        Session sesion = Session.getInstance(propiedades, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(config.usuario(), config.clave());
            }
        });
        try {
            MimeMessage mensaje = new MimeMessage(sesion);
            mensaje.setFrom(new InternetAddress(config.remitente()));
            mensaje.setRecipients(Message.RecipientType.TO, InternetAddress.parse(correo.destinatario(), false));
            mensaje.setSubject(correo.asunto(), "UTF-8");
            mensaje.setText(correo.cuerpo(), "UTF-8");
            Transport.send(mensaje);
        } catch (MessagingException excepcion) {
            throw new EmailSenderException("No se pudo enviar el correo: " + excepcion.getMessage(), excepcion);
        }
    }
}