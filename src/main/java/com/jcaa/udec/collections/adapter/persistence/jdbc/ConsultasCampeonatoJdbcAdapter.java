package com.jcaa.udec.collections.adapter.persistence.jdbc;

import com.jcaa.udec.collections.domain.core.exception.ConsultaFallidaException;
import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;
import com.jcaa.udec.collections.domain.port.out.ConsultasCampeonatoPort;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ConsultasCampeonatoJdbcAdapter implements ConsultasCampeonatoPort {

    private static final String SQL_JUGADORES_DE_EQUIPO = """
            SELECT j.nombre AS jugador, j.posicion, j.dorsal, e.nombre AS equipo
            FROM jugadores j
            JOIN equipos e ON e.id_equipo = j.id_equipo
            WHERE LOWER(e.nombre) = LOWER(?)
            ORDER BY j.dorsal
            """;

    private static final String SQL_PARTIDOS_DE_JORNADA = """
            SELECT p.fecha, p.jornada, el.nombre AS local, ev.nombre AS visitante, es.nombre AS estadio
            FROM partidos p
            JOIN equipos el ON el.id_equipo = p.id_local
            JOIN equipos ev ON ev.id_equipo = p.id_visitante
            JOIN estadios es ON es.id_estadio = p.id_estadio
            WHERE p.jornada = ?
            ORDER BY p.fecha, p.id_partido
            """;

    private static final String SQL_MAXIMOS_GOLEADORES = """
            SELECT j.nombre AS jugador, e.nombre AS equipo, COUNT(g.id_gol) AS goles
            FROM goles g
            JOIN jugadores j ON j.id_jugador = g.id_jugador
            JOIN equipos e ON e.id_equipo = j.id_equipo
            GROUP BY j.id_jugador, j.nombre, e.nombre
            ORDER BY goles DESC, j.nombre
            LIMIT ?
            """;

    private static final String SQL_PARTIDOS_EN_ESTADIO = """
            SELECT p.fecha, p.jornada, el.nombre AS local, ev.nombre AS visitante, es.nombre AS estadio
            FROM partidos p
            JOIN estadios es ON es.id_estadio = p.id_estadio
            JOIN equipos el ON el.id_equipo = p.id_local
            JOIN equipos ev ON ev.id_equipo = p.id_visitante
            WHERE LOWER(es.nombre) = LOWER(?) AND p.fecha BETWEEN ? AND ?
            ORDER BY p.fecha, p.id_partido
            """;

    private static final String SQL_GOLES_POR_EQUIPO = """
            SELECT e.nombre AS equipo, COUNT(g.id_gol) AS goles_a_favor
            FROM equipos e
            LEFT JOIN jugadores j ON j.id_equipo = e.id_equipo
            LEFT JOIN goles g ON g.id_jugador = j.id_jugador
            GROUP BY e.id_equipo, e.nombre
            ORDER BY goles_a_favor DESC, e.nombre
            """;

    @Override
    public ResultadoConsulta jugadoresDeEquipo(String nombreEquipo) {
        return ejecutar("Jugadores de un equipo", SQL_JUGADORES_DE_EQUIPO,
                sentencia -> sentencia.setString(1, nombreEquipo));
    }

    @Override
    public ResultadoConsulta partidosDeJornada(int jornada) {
        return ejecutar("Partidos de una jornada", SQL_PARTIDOS_DE_JORNADA,
                sentencia -> sentencia.setInt(1, jornada));
    }

    @Override
    public ResultadoConsulta maximosGoleadores(int limite) {
        return ejecutar("Maximos goleadores", SQL_MAXIMOS_GOLEADORES,
                sentencia -> sentencia.setInt(1, limite));
    }

    @Override
    public ResultadoConsulta partidosEnEstadio(String nombreEstadio, LocalDate desde, LocalDate hasta) {
        return ejecutar("Partidos en un estadio por rango de fechas", SQL_PARTIDOS_EN_ESTADIO, sentencia -> {
            sentencia.setString(1, nombreEstadio);
            sentencia.setDate(2, Date.valueOf(desde));
            sentencia.setDate(3, Date.valueOf(hasta));
        });
    }

    @Override
    public ResultadoConsulta golesPorEquipo() {
        return ejecutar("Goles a favor por equipo", SQL_GOLES_POR_EQUIPO, sentencia -> { });
    }

    private ResultadoConsulta ejecutar(String nombreConsulta, String sql, AsignadorParametros asignador) {
        try (Connection conexion = ConexionBaseDatos.obtener();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            asignador.asignar(sentencia);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return convertir(nombreConsulta, resultado);
            }
        } catch (SQLException excepcion) {
            throw new ConsultaFallidaException("No se pudo ejecutar la consulta '" + nombreConsulta
                    + "' contra la base de datos: " + excepcion.getMessage(), excepcion);
        }
    }

    private ResultadoConsulta convertir(String nombreConsulta, ResultSet resultado) throws SQLException {
        ResultSetMetaData metadatos = resultado.getMetaData();
        int cantidadColumnas = metadatos.getColumnCount();
        List<String> columnas = new ArrayList<>();
        for (int i = 1; i <= cantidadColumnas; i++) {
            columnas.add(metadatos.getColumnLabel(i));
        }
        List<List<Object>> filas = new ArrayList<>();
        while (resultado.next()) {
            List<Object> fila = new ArrayList<>();
            for (int i = 1; i <= cantidadColumnas; i++) {
                fila.add(resultado.getObject(i));
            }
            filas.add(fila);
        }
        return new ResultadoConsulta(nombreConsulta, columnas, filas);
    }

    @FunctionalInterface
    private interface AsignadorParametros {
        void asignar(PreparedStatement sentencia) throws SQLException;
    }
}