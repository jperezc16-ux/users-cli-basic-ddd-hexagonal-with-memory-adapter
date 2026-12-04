package com.jcaa.udec.collections.domain.core.exception;

public class ConsultaFallidaException extends RuntimeException {

    public ConsultaFallidaException(String mensaje) {
        super(mensaje);
    }

    public ConsultaFallidaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}