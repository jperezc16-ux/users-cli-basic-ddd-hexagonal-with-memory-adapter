package com.jcaa.udec.collections.domain.core.exception;

public class ExportacionFallidaException extends RuntimeException {

    public ExportacionFallidaException(String mensaje) {
        super(mensaje);
    }

    public ExportacionFallidaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}