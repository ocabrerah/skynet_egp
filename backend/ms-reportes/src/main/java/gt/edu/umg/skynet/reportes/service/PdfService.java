package gt.edu.umg.skynet.reportes.service;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;
import gt.edu.umg.skynet.reportes.dto.*;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Generacion de reportes PDF con OpenPDF (REQ-040).
 * Encabezado corporativo, filtros aplicados y numeracion de paginas.
 */
@Service
public class PdfService {

    private static final Color AZUL = new Color(15, 76, 129);
    private static final Color GRIS = new Color(107, 114, 128);
    private static final Color CLARO = new Color(243, 246, 250);
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ParametroService parametros;

    public PdfService(ParametroService parametros) {
        this.parametros = parametros;
    }

    public byte[] visitas(List<VisitaDto> visitas, LocalDate desde, LocalDate hasta, String usuario) {
        Document doc = new Document(PageSize.A4.rotate(), 32, 32, 32, 42);
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            PdfWriter writer = PdfWriter.getInstance(doc, salida);
            writer.setPageEvent(new PiePagina());
            doc.open();
            encabezado(doc, "Reporte de visitas tecnicas",
                    "Periodo: " + (desde != null ? FECHA.format(desde) : "inicio") + " al "
                            + (hasta != null ? FECHA.format(hasta) : "hoy")
                            + "  |  Total de registros: " + visitas.size(), usuario);

            PdfPTable tabla = new PdfPTable(new float[]{0.5f, 1.4f, 2.6f, 2.2f, 1.8f, 1.3f, 1.5f, 1.5f, 0.9f});
            tabla.setWidthPercentage(100);
            cabecera(tabla, "No.", "Fecha programada", "Cliente", "Tecnico", "Tipo de visita",
                    "Estado", "Ingreso", "Egreso", "Min.");

            int i = 1;
            for (VisitaDto v : visitas) {
                boolean alterna = i % 2 == 0;
                fila(tabla, alterna,
                        String.valueOf(i++),
                        v.fechaProgramada() != null ? FECHA_HORA.format(v.fechaProgramada()) : "-",
                        txt(v.clienteNombre()),
                        txt(v.tecnicoNombre()),
                        txt(v.tipoVisita()),
                        txt(v.estado()),
                        v.registro() != null && v.registro().ingresoFechaHora() != null
                                ? FECHA_HORA.format(v.registro().ingresoFechaHora()) : "-",
                        v.registro() != null && v.registro().egresoFechaHora() != null
                                ? FECHA_HORA.format(v.registro().egresoFechaHora()) : "-",
                        v.registro() != null && v.registro().duracionMinutos() != null
                                ? String.valueOf(v.registro().duracionMinutos()) : "-");
            }
            doc.add(tabla);
            doc.close();
            return salida.toByteArray();
        } catch (DocumentException ex) {
            throw new IllegalStateException("No se pudo generar el PDF de visitas", ex);
        }
    }

    public byte[] clientes(List<ClienteDto> clientes, String usuario) {
        Document doc = new Document(PageSize.A4.rotate(), 32, 32, 32, 42);
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            PdfWriter writer = PdfWriter.getInstance(doc, salida);
            writer.setPageEvent(new PiePagina());
            doc.open();
            encabezado(doc, "Reporte de clientes",
                    "Total de registros: " + clientes.size(), usuario);

            PdfPTable tabla = new PdfPTable(new float[]{0.5f, 2.6f, 1.3f, 3.2f, 1.6f, 1.4f, 2.2f, 1.0f});
            tabla.setWidthPercentage(100);
            cabecera(tabla, "No.", "Cliente", "NIT", "Direccion", "Municipio", "Telefono", "Correo", "Estado");

            int i = 1;
            for (ClienteDto c : clientes) {
                fila(tabla, i % 2 == 0,
                        String.valueOf(i++),
                        txt(c.nombre()),
                        txt(c.nit()),
                        txt(c.direccion()),
                        txt(c.municipio()),
                        txt(c.telefono()),
                        txt(c.email()),
                        c.activo() ? "Activo" : "Inactivo");
            }
            doc.add(tabla);
            doc.close();
            return salida.toByteArray();
        } catch (DocumentException ex) {
            throw new IllegalStateException("No se pudo generar el PDF de clientes", ex);
        }
    }

    public byte[] visita(VisitaDto v, String usuario) {
        Document doc = new Document(PageSize.A4, 42, 42, 42, 52);
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            PdfWriter writer = PdfWriter.getInstance(doc, salida);
            writer.setPageEvent(new PiePagina());
            doc.open();
            encabezado(doc, "Reporte de visita tecnica No. " + v.id(),
                    "Emitido el " + FECHA_HORA.format(LocalDateTime.now()), usuario);

            doc.add(subtitulo("Datos generales"));
            PdfPTable datos = new PdfPTable(new float[]{1.1f, 2.4f, 1.1f, 2.4f});
            datos.setWidthPercentage(100);
            par(datos, "Cliente", txt(v.clienteNombre()));
            par(datos, "Estado", txt(v.estado()));
            par(datos, "Direccion", txt(v.clienteDireccion()));
            par(datos, "Telefono", txt(v.clienteTelefono()));
            par(datos, "Tecnico asignado", txt(v.tecnicoNombre()));
            par(datos, "Tipo de visita", txt(v.tipoVisita()));
            par(datos, "Fecha programada", v.fechaProgramada() != null ? FECHA_HORA.format(v.fechaProgramada()) : "-");
            par(datos, "Correo del cliente", txt(v.clienteEmail()));
            doc.add(datos);

            doc.add(subtitulo("Marcaciones"));
            PdfPTable marcas = new PdfPTable(new float[]{1.2f, 1.6f, 1.6f, 2.2f});
            marcas.setWidthPercentage(100);
            cabecera(marcas, "Evento", "Fecha y hora", "Coordenadas", "Comentario");
            RegistroDto r = v.registro();
            fila(marcas, false, "Ingreso",
                    r != null && r.ingresoFechaHora() != null ? FECHA_HORA.format(r.ingresoFechaHora()) : "Sin registrar",
                    r != null && r.ingresoLat() != null ? r.ingresoLat() + ", " + r.ingresoLng() : "-",
                    r != null ? txt(r.comentario()) : "-");
            fila(marcas, true, "Egreso",
                    r != null && r.egresoFechaHora() != null ? FECHA_HORA.format(r.egresoFechaHora()) : "Sin registrar",
                    r != null && r.egresoLat() != null ? r.egresoLat() + ", " + r.egresoLng() : "-",
                    r != null && r.duracionMinutos() != null ? "Duracion: " + r.duracionMinutos() + " minutos" : "-");
            doc.add(marcas);

            doc.add(subtitulo("Detalle del servicio"));
            Paragraph obs = new Paragraph(txt(v.observaciones()), fuente(9, false, Color.BLACK));
            obs.setLeading(13);
            obs.setSpacingAfter(8);
            doc.add(obs);

            doc.add(subtitulo("Evidencias"));
            List<EvidenciaDto> evidencias = v.evidencias() == null ? List.of() : v.evidencias();
            if (evidencias.isEmpty()) {
                doc.add(new Paragraph("La visita no tiene evidencias registradas.", fuente(9, false, GRIS)));
            } else {
                PdfPTable ev = new PdfPTable(new float[]{0.9f, 1.6f, 3.6f});
                ev.setWidthPercentage(100);
                cabecera(ev, "Tipo", "Fecha", "Detalle");
                int i = 0;
                for (EvidenciaDto e : evidencias) {
                    String detalle = e.tipo() != null && e.tipo().equals("ARCHIVO")
                            ? "Archivo adjunto: " + txt(e.nombreArchivo())
                            : txt(e.urlOComentario());
                    fila(ev, i++ % 2 == 1, txt(e.tipo()),
                            e.fechaHora() != null ? FECHA_HORA.format(e.fechaHora()) : "-", detalle);
                }
                doc.add(ev);
            }

            if (v.motivoCancelacion() != null && !v.motivoCancelacion().isBlank()) {
                doc.add(subtitulo("Motivo de cancelacion"));
                doc.add(new Paragraph(v.motivoCancelacion(), fuente(9, false, Color.BLACK)));
            }
            doc.close();
            return salida.toByteArray();
        } catch (DocumentException ex) {
            throw new IllegalStateException("No se pudo generar el PDF de la visita", ex);
        }
    }

    private void encabezado(Document doc, String titulo, String subtitulo, String usuario) throws DocumentException {
        PdfPTable marca = new PdfPTable(new float[]{1.2f, 6f});
marca.setWidthPercentage(100);
PdfPCell celdaLogo = new PdfPCell();
celdaLogo.setBorder(0);
byte[] logo = LogoReporte.bytes();
if (logo != null) {
    try {
        Image img = Image.getInstance(logo);
        img.scaleToFit(70, 45);
        celdaLogo.addElement(img);
    } catch (java.io.IOException | BadElementException ex) {
        // si el logo falla, el reporte se genera sin el
    }
}
PdfPCell celdaTexto = new PdfPCell();
celdaTexto.setBorder(0);
celdaTexto.setVerticalAlignment(Element.ALIGN_MIDDLE);
celdaTexto.addElement(new Paragraph(parametros.empresa(), fuente(15, true, AZUL)));
celdaTexto.addElement(new Paragraph(parametros.direccion() + "  |  Tel. " + parametros.telefono(),
        fuente(8, false, GRIS)));
marca.addCell(celdaLogo);
marca.addCell(celdaTexto);
marca.setSpacingAfter(10);
doc.add(marca);

        Paragraph t = new Paragraph(titulo, fuente(16, true, new Color(31, 41, 55)));
        t.setSpacingAfter(3);
        doc.add(t);
        doc.add(new Paragraph(subtitulo, fuente(9, false, GRIS)));
        Paragraph meta = new Paragraph("Generado por: " + txt(usuario) + "  |  "
                + FECHA_HORA.format(LocalDateTime.now()), fuente(8, false, GRIS));
        meta.setSpacingAfter(10);
        doc.add(meta);

        PdfPTable linea = new PdfPTable(1);
        linea.setWidthPercentage(100);
        PdfPCell celda = new PdfPCell(new Phrase(" "));
        celda.setBorder(0);
        celda.setBackgroundColor(AZUL);
        celda.setFixedHeight(2.5f);
        linea.addCell(celda);
        linea.setSpacingAfter(12);
        doc.add(linea);
    }

    private Paragraph subtitulo(String texto) {
        Paragraph p = new Paragraph(texto, fuente(11, true, AZUL));
        p.setSpacingBefore(8);
        p.setSpacingAfter(6);
        return p;
    }

    private void cabecera(PdfPTable tabla, String... titulos) {
        for (String titulo : titulos) {
            PdfPCell celda = new PdfPCell(new Phrase(titulo, fuente(8.5f, true, Color.WHITE)));
            celda.setBackgroundColor(AZUL);
            celda.setPadding(6);
            celda.setHorizontalAlignment(Element.ALIGN_CENTER);
            celda.setVerticalAlignment(Element.ALIGN_MIDDLE);
            celda.setBorderColor(new Color(220, 226, 235));
            tabla.addCell(celda);
        }
        tabla.setHeaderRows(1);
    }

    private void fila(PdfPTable tabla, boolean alterna, String... valores) {
        for (String valor : valores) {
            PdfPCell celda = new PdfPCell(new Phrase(valor, fuente(8.5f, false, new Color(31, 41, 55))));
            celda.setPadding(5);
            celda.setBackgroundColor(alterna ? CLARO : Color.WHITE);
            celda.setBorderColor(new Color(226, 232, 240));
            celda.setVerticalAlignment(Element.ALIGN_MIDDLE);
            tabla.addCell(celda);
        }
    }

    private void par(PdfPTable tabla, String etiqueta, String valor) {
        PdfPCell k = new PdfPCell(new Phrase(etiqueta, fuente(8.5f, true, AZUL)));
        k.setBackgroundColor(CLARO);
        k.setPadding(6);
        k.setBorderColor(new Color(226, 232, 240));
        tabla.addCell(k);
        PdfPCell v = new PdfPCell(new Phrase(valor, fuente(8.5f, false, new Color(31, 41, 55))));
        v.setPadding(6);
        v.setBorderColor(new Color(226, 232, 240));
        tabla.addCell(v);
    }

    private Font fuente(float tamano, boolean negrita, Color color) {
        return FontFactory.getFont(FontFactory.HELVETICA, tamano,
                negrita ? Font.BOLD : Font.NORMAL, color);
    }

    private String txt(String valor) {
        return valor == null || valor.isBlank() ? "-" : valor;
    }

    /** Pie de pagina con la leyenda de confidencialidad y el numero de pagina. */
    private static class PiePagina extends PdfPageEventHelper {
        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfPTable pie = new PdfPTable(2);
            pie.setTotalWidth(document.getPageSize().getWidth() - document.leftMargin() - document.rightMargin());
            try {
                pie.setWidths(new float[]{3f, 1f});
                PdfPCell izq = new PdfPCell(new Phrase("SkyNet S.A. - Documento confidencial generado por el sistema EGP",
                        FontFactory.getFont(FontFactory.HELVETICA, 7.5f, Font.NORMAL, GRIS)));
                izq.setBorder(0);
                PdfPCell der = new PdfPCell(new Phrase("Pagina " + writer.getPageNumber(),
                        FontFactory.getFont(FontFactory.HELVETICA, 7.5f, Font.NORMAL, GRIS)));
                der.setBorder(0);
                der.setHorizontalAlignment(Element.ALIGN_RIGHT);
                pie.addCell(izq);
                pie.addCell(der);
                pie.writeSelectedRows(0, -1, document.leftMargin(),
                        document.bottomMargin() - 12, writer.getDirectContent());
            } catch (DocumentException ignored) {
                // El pie es informativo: un fallo no debe romper el reporte.
            }
        }
    }
}
