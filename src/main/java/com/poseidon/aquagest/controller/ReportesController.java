package com.poseidon.aquagest.controller;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.poseidon.aquagest.model.ConsumoPos;
import com.poseidon.aquagest.model.Reserva;
import com.poseidon.aquagest.repository.ConsumoPosRepository;
import com.poseidon.aquagest.repository.ReservaRepository;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Controller
@RequestMapping("/reportes")
public class ReportesController {

    private final ReservaRepository reservaRepo;
    private final ConsumoPosRepository consumoRepo;

    public ReportesController(ReservaRepository reservaRepo, ConsumoPosRepository consumoRepo) {
        this.reservaRepo = reservaRepo;
        this.consumoRepo = consumoRepo;
    }

    // Exportar Excel (.xlsx) con Apache POI (SDD-21)
    @GetMapping("/ventas/excel")
    public ResponseEntity<byte[]> exportarVentasExcel() throws Exception {
        List<Reserva> reservas = reservaRepo.findAll();
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Ventas y Reservas");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Código");
            header.createCell(1).setCellValue("Visitante");
            header.createCell(2).setCellValue("Plan");
            header.createCell(3).setCellValue("Fecha Visita");
            header.createCell(4).setCellValue("Personas");
            header.createCell(5).setCellValue("Total");
            header.createCell(6).setCellValue("Estado");

            int rowIdx = 1;
            for (Reserva r : reservas) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(r.getCodigoReserva());
                row.createCell(1).setCellValue(r.getUsuario().getNombreCompleto());
                row.createCell(2).setCellValue(r.getPlan().getNombrePlan());
                row.createCell(3).setCellValue(r.getFechaVisita().toString());
                row.createCell(4).setCellValue(r.getCantidadPersonas());
                row.createCell(5).setCellValue(r.getTotalEstimado().doubleValue());
                row.createCell(6).setCellValue(r.getEstado());
            }
            workbook.write(out);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Ventas_Poseidon.xlsx")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(out.toByteArray());
        }
    }

    // Exportar Cierre de Caja PDF (.pdf) con OpenPDF (SDD-24)
    @GetMapping("/cierre-caja/pdf")
    public ResponseEntity<byte[]> exportarCierreCajaPdf() throws Exception {
        List<ConsumoPos> consumos = consumoRepo.findAll();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document();
        PdfWriter.getInstance(doc, out);
        doc.open();
        doc.add(new Paragraph("POSEIDÓN SPLASH RESORT - CIERRE DE CAJA POS"));
        doc.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(4);
        table.addCell("Manilla");
        table.addCell("Concepto");
        table.addCell("Tipo");
        table.addCell("Valor Total");

        for (ConsumoPos c : consumos) {
            table.addCell(c.getManilla().getCodigoQr());
            table.addCell(c.getConcepto());
            table.addCell(c.getTipo());
            table.addCell("$" + c.getValorTotal());
        }
        doc.add(table);
        doc.add(new Paragraph(" "));
        doc.add(new Paragraph("Firma Responsable: ___________________________"));
        doc.close();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Cierre_Caja_Poseidon.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(out.toByteArray());
    }

    // Exportar Informe Ejecutivo Word (.docx) con Apache POI (SDD-25)
    @GetMapping("/ejecutivo/word")
    public ResponseEntity<byte[]> exportarInformeWord() throws Exception {
        try (XWPFDocument doc = new XWPFDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            XWPFParagraph p1 = doc.createParagraph();
            XWPFRun r1 = p1.createRun();
            r1.setBold(true);
            r1.setFontSize(16);
            r1.setText("INFORME EJECUTIVO - POSEIDÓN SPLASH RESORT (AQUAGEST)");

            XWPFParagraph p2 = doc.createParagraph();
            XWPFRun r2 = p2.createRun();
            r2.setText("Total de reservas registradas: " + reservaRepo.count());
            r2.addBreak();
            r2.setText("Total de consumos POS acumulados: $" + consumoRepo.sumarTotalConsumos());

            doc.write(out);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Informe_Ejecutivo_Poseidon.docx")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                    .body(out.toByteArray());
        }
    }
}
