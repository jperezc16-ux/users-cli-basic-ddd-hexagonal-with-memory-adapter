package com.jcaa.udec.collections.adapter.export;

import com.jcaa.udec.collections.domain.core.exception.ExportacionFallidaException;
import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;
import com.jcaa.udec.collections.domain.port.out.ExportadorReportePort;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ExportadorExcel implements ExportadorReportePort {

    static {
        System.setProperty("org.apache.logging.log4j.simplelog.StatusLogger.level", "OFF");
    }

    private static final int MAXIMO_CARACTERES_HOJA = 31;
    private static final int MAXIMO_ANCHO_COLUMNA = 60;

    @Override
    public String formato() {
        return "EXCEL";
    }

    @Override
    public Path exportar(ResultadoConsulta resultado, Path directorio) {
        Path destino = directorio.resolve(NombresArchivo.para(resultado.nombreConsulta(), "xlsx"));
        try (XSSFWorkbook libro = new XSSFWorkbook(); OutputStream salida = Files.newOutputStream(destino)) {
            Sheet hoja = libro.createSheet(nombreHoja(resultado.nombreConsulta()));
            CellStyle estiloEncabezado = libro.createCellStyle();
            Font negrita = libro.createFont();
            negrita.setBold(true);
            estiloEncabezado.setFont(negrita);

            int columnas = resultado.columnas().size();
            int[] anchos = new int[columnas];
            Row encabezado = hoja.createRow(0);
            for (int i = 0; i < columnas; i++) {
                Cell celda = encabezado.createCell(i);
                celda.setCellValue(resultado.columnas().get(i));
                celda.setCellStyle(estiloEncabezado);
                anchos[i] = resultado.columnas().get(i).length();
            }

            int numeroFila = 1;
            for (List<Object> fila : resultado.filas()) {
                Row filaExcel = hoja.createRow(numeroFila++);
                for (int i = 0; i < columnas; i++) {
                    Object valor = fila.get(i);
                    if (valor == null) {
                        continue;
                    }
                    Cell celda = filaExcel.createCell(i);
                    if (valor instanceof Number numero) {
                        celda.setCellValue(numero.doubleValue());
                    } else {
                        celda.setCellValue(String.valueOf(valor));
                    }
                    anchos[i] = Math.max(anchos[i], String.valueOf(valor).length());
                }
            }
            for (int i = 0; i < columnas; i++) {
                hoja.setColumnWidth(i, (Math.min(anchos[i], MAXIMO_ANCHO_COLUMNA) + 2) * 256);
            }
            libro.write(salida);
        } catch (IOException excepcion) {
            throw new ExportacionFallidaException(
                    "No se pudo escribir el archivo Excel: " + excepcion.getMessage(), excepcion);
        }
        return destino;
    }

    private static String nombreHoja(String nombreConsulta) {
        String limpio = nombreConsulta.replaceAll("[\\\\/?*\\[\\]:]", "-");
        return limpio.length() > MAXIMO_CARACTERES_HOJA ? limpio.substring(0, MAXIMO_CARACTERES_HOJA) : limpio;
    }
}