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

    private static final String SQL_CLASIFICACION = """
            WITH goles_partido AS (
                SELECT g.id_partido, j.id_equipo, COUNT(*) AS goles
                FROM goles g
                JOIN jugadores j ON j.id_jugador = g.id_jugador
                GROUP BY g.id_partido, j.id_equipo
            ),
            resultados AS (
                SELECT p.id_partido, p.id_local AS id_equipo,
                       COALESCE(gl.goles, 0) AS goles_favor, COALESCE(gv.goles, 0) AS goles_contra
                FROM partidos p
                LEFT JOIN goles_partido gl ON gl.id_partido = p.id_partido AND gl.id_equipo = p.id_local
                LEFT JOIN goles_partido gv ON gv.id_partido = p.id_partido AND gv.id_equipo = p.id_visitante
                UNION ALL
                SELECT p.id_partido, p.id_visitante AS id_equipo,
                       COALESCE(gv.goles, 0) AS goles_favor, COALESCE(gl.goles, 0) AS goles_contra
                FROM partidos p
                LEFT JOIN goles_partido gl ON gl.id_partido = p.id_partido AND gl.id_equipo = p.id_local
                LEFT JOIN goles_partido gv ON gv.id_partido = p.id_partido AND gv.id_equipo = p.id_visitante
            )
            SELECT e.nombre AS equipo,
                   COUNT(r.id_partido) AS pj,
                   COUNT(*) FILTER (WHERE r.goles_favor > r.goles_contra) AS pg,
                   COUNT(*) FILTER (WHERE r.goles_favor = r.goles_contra) AS pe,
                   COUNT(*) FILTER (WHERE r.goles_favor < r.goles_contra) AS pp,
                   COALESCE(SUM(r.goles_favor), 0) AS gf,
                   COALESCE(SUM(r.goles_contra), 0) AS gc,
                   COALESCE(SUM(r.goles_favor - r.goles_contra), 0) AS dg,
                   COUNT(*) FILTER (WHERE r.goles_favor > r.goles_contra) * 3
                       + COUNT(*) FILTER (WHERE r.goles_favor = r.goles_contra) AS puntos
            FROM equipos e
            LEFT JOIN resultados r ON r.id_equipo = e.id_equipo
            GROUP BY e.id_equipo, e.nombre
            ORDER BY puntos DESC, dg DESC, gf DESC, e.nombre
            """;

    private static final String SQL_ENFRENTAMIENTOS_PREVIOS = """
            SELECT p.fecha, p.jornada, el.nombre AS local, ev.nombre AS visitante, es.nombre AS estadio,
                   (SELECT COUNT(*) FROM goles g JOIN jugadores j ON j.id_jugador = g.id_jugador
                     WHERE g.id_partido = p.id_partido AND j.id_equipo = p.id_local) AS goles_local,
                   (SELECT COUNT(*) FROM goles g JOIN jugadores j ON j.id_jugador = g.id_jugador
                     WHERE g.id_partido = p.id_partido AND j.id_equipo = p.id_visitante) AS goles_visitante
            FROM partidos p
            JOIN equipos el ON el.id_equipo = p.id_local
            JOIN equipos ev ON ev.id_equipo = p.id_visitante
            JOIN estadios es ON es.id_estadio = p.id_estadio
            WHERE (LOWER(el.nombre) = LOWER(?) AND LOWER(ev.nombre) = LOWER(?))
               OR (LOWER(el.nombre) = LOWER(?) AND LOWER(ev.nombre) = LOWER(?))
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

    @Override
    public ResultadoConsulta clasificacionEquipos() {
        return ejecutar("Clasificacion de los equipos", SQL_CLASIFICACION, sentencia -> { });
    }

    @Override
    public ResultadoConsulta enfrentamientosPrevios(String primerEquipo, String segundoEquipo) {
        return ejecutar("Enfrentamientos previos entre dos equipos", SQL_ENFRENTAMIENTOS_PREVIOS, sentencia -> {
            sentencia.setString(1, primerEquipo);
            sentencia.setString(2, segundoEquipo);
            sentencia.setString(3, segundoEquipo);
            sentencia.setString(4, primerEquipo);
        });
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