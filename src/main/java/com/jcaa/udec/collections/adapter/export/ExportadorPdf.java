package com.jcaa.udec.collections.adapter.export;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.jcaa.udec.collections.domain.core.exception.ExportacionFallidaException;
import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;
import com.jcaa.udec.collections.domain.port.out.ExportadorReportePort;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExportadorPdf implements ExportadorReportePort {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public String formato() {
        return "PDF";
    }

    @Override
    public Path exportar(ResultadoConsulta resultado, Path directorio) {
        Path destino = directorio.resolve(NombresArchivo.para(resultado.nombreConsulta(), "pdf"));
        Document documento = new Document(PageSize.A4.rotate(), 36, 36, 36, 36);
        try (OutputStream salida = Files.newOutputStream(destino)) {
            PdfWriter.getInstance(documento, salida);
            documento.open();

            Font titulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Font normal = FontFactory.getFont(FontFactory.HELVETICA, 10);
            Font encabezado = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.WHITE);

            documento.add(new Paragraph(resultado.nombreConsulta(), titulo));
            documento.add(new Paragraph("Generado: " + LocalDateTime.now().format(FECHA)
                    + "   |   Registros: " + resultado.cantidadRegistros(), normal));
            documento.add(Chunk.NEWLINE);

            PdfPTable tabla = new PdfPTable(resultado.columnas().size());
            tabla.setWidthPercentage(100);
            for (String columna : resultado.columnas()) {
                PdfPCell celda = new PdfPCell(new Phrase(columna, encabezado));
                celda.setBackgroundColor(new BaseColor(52, 73, 94));
                celda.setPadding(5);
                tabla.addCell(celda);
            }
            for (List<Object> fila : resultado.filas()) {
                for (Object valor : fila) {
                    PdfPCell celda = new PdfPCell(new Phrase(valor == null ? "" : String.valueOf(valor), normal));
                    celda.setPadding(4);
                    tabla.addCell(celda);
                }
            }
            documento.add(tabla);
            documento.close();
        } catch (IOException | DocumentException excepcion) {
            throw new ExportacionFallidaException(
                    "No se pudo escribir el archivo PDF: " + excepcion.getMessage(), excepcion);
        }
        return destino;
    }
}