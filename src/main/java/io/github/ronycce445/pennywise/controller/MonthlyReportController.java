package io.github.ronycce445.pennywise.controller;

import io.github.ronycce445.pennywise.dto.MonthlyReportResponse;
import io.github.ronycce445.pennywise.service.MonthlyReportService;
import io.github.ronycce445.pennywise.service.ReportExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.nio.charset.StandardCharsets;


import java.time.LocalDate;



@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class MonthlyReportController {

    private final MonthlyReportService monthlyReportService;
    private final ReportExportService reportExportService;

    @GetMapping("/monthly")
    public ResponseEntity<MonthlyReportResponse> getMonthlyReport(
            @RequestParam LocalDate month) {

        MonthlyReportResponse response =
                monthlyReportService.generateMonthlyReport(month);

        return ResponseEntity.ok(response);
    }


    @GetMapping(value = "/monthly/export/csv", produces = "text/csv")
    public ResponseEntity<byte[]> exportMonthlyReportCsv(
            @RequestParam LocalDate month) {

        String csv = reportExportService.generateMonthlyReportCsv(month);

        byte[] csvBytes = csv.getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=monthly-report-" + month + ".csv"
                )
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvBytes);
    }

    @GetMapping(value = "/monthly/export/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> exportMonthlyReportPdf(
            @RequestParam LocalDate month) {

        byte[] pdf = reportExportService.generateMonthlyReportPdf(month);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=monthly-report-" + month + ".pdf"
                )
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

}