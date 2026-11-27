package gt.edu.umg.skynet.reportes.service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;

import gt.edu.umg.skynet.reportes.dto.ClienteDto;
import gt.edu.umg.skynet.reportes.dto.VisitaDto;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Exportacion de reportes a Excel con formato corporativo (REQ-041). */
@Service
public class ExcelService {

    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public byte[] visitas(List<VisitaDto> visitas) {
        String[] columnas = {"No.", "Fecha programada", "Cliente", "Direccion", "Tecnico",
                "Tipo de visita", "Estado", "Ingreso", "Egreso", "Duracion (min)", "Observaciones"};
        try (Workbook libro = new XSSFWorkbook(); ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            Hoja hoja = crearHoja(libro, "Visitas", "Reporte de visitas tecnicas", columnas);
            int fila = 4;
            int i = 1;
            for (VisitaDto v : visitas) {
                Row r = hoja.hoja().createRow(fila++);
                int c = 0;
                celda(r, c++, i++);
                celda(r, c++, v.fechaProgramada() != null ? FECHA_HORA.format(v.fechaProgramada()) : "-");
                celda(r, c++, v.clienteNombre());
                celda(r, c++, v.clienteDireccion());
                celda(r, c++, v.tecnicoNombre());
                celda(r, c++, v.tipoVisita());
                celda(r, c++, v.estado());
                celda(r, c++, v.registro() != null && v.registro().ingresoFechaHora() != null
                        ? FECHA_HORA.format(v.registro().ingresoFechaHora()) : "-");
                celda(r, c++, v.registro() != null && v.registro().egresoFechaHora() != null
                        ? FECHA_HORA.format(v.registro().egresoFechaHora()) : "-");
                celda(r, c++, v.registro() != null && v.registro().duracionMinutos() != null
                        ? String.valueOf(v.registro().duracionMinutos()) : "-");
                celda(r, c, v.observaciones());
            }
            hoja.ajustar();
            agregarLogo(libro, hoja.hoja(), columnas.length);
            libro.write(salida);
            return salida.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo generar el Excel de visitas", ex);
        }
    }

    public byte[] clientes(List<ClienteDto> clientes) {
        String[] columnas = {"No.", "Cliente", "NIT", "Direccion", "Departamento", "Municipio",
                "Telefono", "Correo", "Estado"};
        try (Workbook libro = new XSSFWorkbook(); ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            Hoja hoja = crearHoja(libro, "Clientes", "Reporte de clientes", columnas);
            int fila = 4;
            int i = 1;
            for (ClienteDto c : clientes) {
                Row r = hoja.hoja().createRow(fila++);
                int col = 0;
                celda(r, col++, i++);
                celda(r, col++, c.nombre());
                celda(r, col++, c.nit());
                celda(r, col++, c.direccion());
                celda(r, col++, c.departamento());
                celda(r, col++, c.municipio());
                celda(r, col++, c.telefono());
                celda(r, col++, c.email());
                celda(r, col, c.activo() ? "Activo" : "Inactivo");
            }
            hoja.ajustar();
            agregarLogo(libro, hoja.hoja(), columnas.length);
            libro.write(salida);
            return salida.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo generar el Excel de clientes", ex);
        }
    }

    private Hoja crearHoja(Workbook libro, String nombre, String titulo, String[] columnas) {
        Sheet s = libro.createSheet(nombre);
        CellStyle tituloEstilo = libro.createCellStyle();
        Font fuenteTitulo = libro.createFont();
        fuenteTitulo.setBold(true);
        fuenteTitulo.setFontHeightInPoints((short) 15);
        fuenteTitulo.setColor(IndexedColors.DARK_BLUE.getIndex());
        tituloEstilo.setFont(fuenteTitulo);

        Row filaTitulo = s.createRow(0);
        Cell celdaTitulo = filaTitulo.createCell(0);
        celdaTitulo.setCellValue(titulo);
        celdaTitulo.setCellStyle(tituloEstilo);
        s.addMergedRegion(new CellRangeAddress(0, 0, 0, columnas.length - 1));

        Row subtitulo = s.createRow(1);
        filaTitulo.setHeightInPoints(30);      
        subtitulo.setHeightInPoints(20);       
        Cell celdaSub = subtitulo.createCell(0);
        celdaSub.setCellValue("SkyNet S.A. | Generado el " + FECHA_HORA.format(LocalDateTime.now()));
        CellStyle subEstilo = libro.createCellStyle();
        Font fuenteSub = libro.createFont();
        fuenteSub.setItalic(true);
        fuenteSub.setFontHeightInPoints((short) 9);
        fuenteSub.setColor(IndexedColors.GREY_50_PERCENT.getIndex());
        subEstilo.setFont(fuenteSub);
        celdaSub.setCellStyle(subEstilo);
        s.addMergedRegion(new CellRangeAddress(1, 1, 0, columnas.length - 1));

        CellStyle cabeceraEstilo = libro.createCellStyle();
        Font fuenteCabecera = libro.createFont();
        fuenteCabecera.setBold(true);
        fuenteCabecera.setColor(IndexedColors.WHITE.getIndex());
        cabeceraEstilo.setFont(fuenteCabecera);
        cabeceraEstilo.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        cabeceraEstilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        cabeceraEstilo.setAlignment(HorizontalAlignment.CENTER);
        cabeceraEstilo.setVerticalAlignment(VerticalAlignment.CENTER);
        cabeceraEstilo.setBorderBottom(BorderStyle.THIN);
        cabeceraEstilo.setBorderTop(BorderStyle.THIN);
        cabeceraEstilo.setBorderLeft(BorderStyle.THIN);
        cabeceraEstilo.setBorderRight(BorderStyle.THIN);

        Row filaCabecera = s.createRow(3);
        filaCabecera.setHeightInPoints(22);
        for (int i = 0; i < columnas.length; i++) {
            Cell c = filaCabecera.createCell(i);
            c.setCellValue(columnas[i]);
            c.setCellStyle(cabeceraEstilo);
        }
        s.createFreezePane(0, 4);
        s.setAutoFilter(new CellRangeAddress(3, 3, 0, columnas.length - 1));
        return new Hoja(s);
    }
private void agregarLogo(Workbook libro, Sheet hoja, int columnas) {
    byte[] logo = LogoReporte.bytes();
    if (logo == null) {
        return;
    }
    try {
        BufferedImage imagen = ImageIO.read(new ByteArrayInputStream(logo));
        int indice = libro.addPicture(logo, Workbook.PICTURE_TYPE_PNG);
        ClientAnchor ancla = libro.getCreationHelper().createClientAnchor();
        ancla.setCol1(columnas - 1);
        ancla.setRow1(0);
        Picture imagenHoja = hoja.createDrawingPatriarch().createPicture(ancla, indice);
        imagenHoja.resize(46.0 / imagen.getHeight());
    } catch (IOException ex) {
        // sin logo, el reporte sigue siendo valido
    }
}

    private void celda(Row fila, int columna, String valor) {
        fila.createCell(columna).setCellValue(valor == null ? "" : valor);
    }

    private void celda(Row fila, int columna, int valor) {
        fila.createCell(columna).setCellValue(valor);
    }

    private record Hoja(Sheet hoja) {
        /** Ajusta cada columna al contenido real (con un maximo de 50 caracteres). */
        void ajustar() {
            int columnas = hoja.getRow(3).getLastCellNum();
            for (int i = 0; i < columnas; i++) {
                int maximo = 10;
                for (int r = 3; r <= hoja.getLastRowNum(); r++) {
                    Row fila = hoja.getRow(r);
                    if (fila == null || fila.getCell(i) == null) {
                        continue;
                    }
                    maximo = Math.max(maximo, fila.getCell(i).toString().length());
                }
                hoja.setColumnWidth(i, Math.min(50, maximo + 2) * 256);
            }
        }
    }
}
