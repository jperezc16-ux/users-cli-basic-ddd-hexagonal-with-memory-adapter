package com.jcaa.udec.collections.adapter.persistence.jdbc;

import com.jcaa.udec.collections.adapter.config.ConfiguracionApp;
import com.jcaa.udec.collections.domain.core.exception.ConsultaFallidaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBaseDatos {
    private static final int SEGUNDOS_ESPERA = 5;

    private ConexionBaseDatos() {
    }

    public static Connection obtener() throws SQLException {
        String url = requerido("db.url");
        String usuario = requerido("db.user");
        String clave = requerido("db.password");
        DriverManager.setLoginTimeout(SEGUNDOS_ESPERA);
        return DriverManager.getConnection(url, usuario, clave);
    }

    private static String requerido(String clave) {
        String valor = ConfiguracionApp.obtener(clave);
        if (valor == null || valor.startsWith("PEGA_AQUI")) {
            throw new ConsultaFallidaException("Falta configurar '" + clave
                    + "' en config.local.properties o en la variable de entorno "
                    + clave.toUpperCase().replace('.', '_') + ".");
        }
        return valor;
    }
}