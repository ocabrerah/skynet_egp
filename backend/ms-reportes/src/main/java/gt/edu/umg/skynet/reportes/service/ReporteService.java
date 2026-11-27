package gt.edu.umg.skynet.reportes.service;

import gt.edu.umg.skynet.reportes.client.ClienteClient;
import gt.edu.umg.skynet.reportes.client.VisitaClient;
import gt.edu.umg.skynet.reportes.dto.ClienteDto;
import gt.edu.umg.skynet.reportes.dto.EnvioResultado;
import gt.edu.umg.skynet.reportes.dto.VisitaDto;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/** Orquesta la obtencion de datos y la generacion de reportes. */
@Service
public class ReporteService {

    private final VisitaClient visitaClient;
    private final ClienteClient clienteClient;
    private final PdfService pdfService;
    private final ExcelService excelService;
    private final EmailService emailService;

    public ReporteService(VisitaClient visitaClient, ClienteClient clienteClient,
                          PdfService pdfService, ExcelService excelService, EmailService emailService) {
        this.visitaClient = visitaClient;
        this.clienteClient = clienteClient;
        this.pdfService = pdfService;
        this.excelService = excelService;
        this.emailService = emailService;
    }

    public byte[] pdfVisitas(LocalDate desde, LocalDate hasta, Long estadoId, Long tecnicoId,
                             Long clienteId, String usuario) {
        List<VisitaDto> visitas = visitaClient.listar(desde, hasta, estadoId, tecnicoId, clienteId);
        return pdfService.visitas(visitas, desde, hasta, usuario);
    }

    public byte[] excelVisitas(LocalDate desde, LocalDate hasta, Long estadoId, Long tecnicoId, Long clienteId) {
        return excelService.visitas(visitaClient.listar(desde, hasta, estadoId, tecnicoId, clienteId));
    }

    public byte[] pdfClientes(boolean soloActivos, String usuario) {
        return pdfService.clientes(clienteClient.listar(soloActivos), usuario);
    }

    public byte[] excelClientes(boolean soloActivos) {
        return excelService.clientes(clienteClient.listar(soloActivos));
    }

    public byte[] pdfVisita(Long id, String usuario) {
        return pdfService.visita(visitaClient.obtener(id), usuario);
    }

    public VisitaDto visita(Long id) {
        return visitaClient.obtener(id);
    }

    public EnvioResultado enviarReporteVisita(Long id) {
        VisitaDto visita = visitaClient.obtener(id);
        byte[] pdf = pdfService.visita(visita, "Sistema");
        return emailService.enviarReporteVisita(visita, pdf);
    }

    public String nombreArchivo(String base, String extension) {
        return base + "_" + LocalDate.now() + "." + extension;
    }
}
