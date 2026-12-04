package com.jcaa.udec.collections.entrypoint.cli;

import com.jcaa.udec.collections.adapter.config.ConfiguracionApp;
import com.jcaa.udec.collections.adapter.email.JavaMailEmailSenderAdapter;
import com.jcaa.udec.collections.adapter.export.ExportadorExcel;
import com.jcaa.udec.collections.adapter.export.ExportadorJson;
import com.jcaa.udec.collections.adapter.export.ExportadorPdf;
import com.jcaa.udec.collections.adapter.persistence.jdbc.ConsultasCampeonatoJdbcAdapter;
import com.jcaa.udec.collections.adapter.persistence.memory.ActualizarEquipoAdapter;
import com.jcaa.udec.collections.adapter.persistence.memory.EliminarEquipoAdapter;
import com.jcaa.udec.collections.adapter.persistence.memory.GuardarEquipoAdapter;
import com.jcaa.udec.collections.adapter.persistence.memory.ObtenerEquiposAdapter;
import com.jcaa.udec.collections.application.service.ActualizarEquipoService;
import com.jcaa.udec.collections.application.service.AgregarEquipoService;
import com.jcaa.udec.collections.application.service.ConsultasCampeonatoService;
import com.jcaa.udec.collections.application.service.EliminarEquipoService;
import com.jcaa.udec.collections.application.service.ExportarResultadoService;
import com.jcaa.udec.collections.application.service.NotificarReporteService;
import com.jcaa.udec.collections.application.service.ObtenerEquipoService;
import com.jcaa.udec.collections.entrypoint.controller.EquipoControlador;

import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class EquipoApp {
    public static void main(String[] args) {
        EquipoControlador controlador = new EquipoControlador(
                new AgregarEquipoService(new GuardarEquipoAdapter()),
                new ObtenerEquipoService(new ObtenerEquiposAdapter()),
                new ActualizarEquipoService(new ActualizarEquipoAdapter()),
                new EliminarEquipoService(new EliminarEquipoAdapter()));
        Scanner entrada = new Scanner(System.in);
        ExportarResultadoService exportacion = new ExportarResultadoService(
                List.of(new ExportadorJson(), new ExportadorExcel(), new ExportadorPdf()), Path.of("reports"));
        NotificarReporteService notificacion = new NotificarReporteService(
                new JavaMailEmailSenderAdapter(), ConfiguracionApp.obtener("mail.to"));
        ConsultasCampeonatoCli consultasCli = new ConsultasCampeonatoCli(
                new ConsultasCampeonatoService(new ConsultasCampeonatoJdbcAdapter()),
                exportacion, notificacion, entrada);
        new EquipoCli(controlador, entrada, consultasCli).ejecutarAccion();
    }
}