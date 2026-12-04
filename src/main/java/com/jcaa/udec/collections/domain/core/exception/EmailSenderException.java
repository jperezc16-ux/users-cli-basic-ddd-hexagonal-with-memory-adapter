package com.jcaa.udec.collections.domain.core.exception;

public class EmailSenderException extends RuntimeException {

    public EmailSenderException(String mensaje) {
        super(mensaje);
    }

    public EmailSenderException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}