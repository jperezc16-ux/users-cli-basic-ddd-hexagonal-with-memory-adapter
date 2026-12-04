package com.jcaa.udec.collections.application.service.ports.in;

public interface NotificarReporteUseCase {

    String notificar(String nombreConsulta, String formato, int cantidadRegistros);
}