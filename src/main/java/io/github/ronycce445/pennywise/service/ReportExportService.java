package io.github.ronycce445.pennywise.service;


import io.github.ronycce445.pennywise.dto.MonthlyReportResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Element;
import com.lowagie.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ReportExportService {

    private final MonthlyReportService monthlyReportService;

    public String generateMonthlyReportCsv(LocalDate month) {

        MonthlyReportResponse report = monthlyReportService.generateMonthlyReport(month);

        StringBuilder csv = new StringBuilder();

        csv.append("Field,Value\n");

        csv.append("Month,").append(report.getMonth()).append("\n");
        csv.append("Total Income,").append(report.getTotalIncome()).append("\n");
        csv.append("Total Expenses,").append(report.getTotalExpenses()).append("\n");
        csv.append("Balance,").append(report.getBalance()).append("\n");

        if (report.getBudget() != null) {
            csv.append("Budget Limit,").append(report.getBudget().getLimit()).append("\n");
            csv.append("Budget Spent,").append(report.getBudget().getSpent()).append("\n");
            csv.append("Budget Remaining,").append(report.getBudget().getRemaining()).append("\n");
            csv.append("Budget Used (%),").append(report.getBudget().getPercentageUsed()).append("\n");
        }

        if (report.getHighestSpendingCategory() != null) {
            csv.append("Highest Spending Category,")
                    .append(report.getHighestSpendingCategory().getCategoryName())
                    .append("\n");

            csv.append("Category Amount,")
                    .append(report.getHighestSpendingCategory().getAmount())
                    .append("\n");
        }

        return csv.toString();
    }

    public byte[] generateMonthlyReportPdf(LocalDate month) {

        MonthlyReportResponse report =
                monthlyReportService.generateMonthlyReport(month);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        Document document = new Document();

        try {
            PdfWriter.getInstance(document, outputStream);

            document.open();

            Font titleFont = FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD, 18
            );

            Font headingFont = FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD, 14
            );

            Font normalFont = FontFactory.getFont(
                    FontFactory.HELVETICA, 11
            );

            Paragraph title = new Paragraph(
                    "PennyWise - Monthly Financial Report",
                    titleFont
            );

            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph(" "));

            document.add(new Paragraph(
                    "Reporting Month: " + report.getMonth(), normalFont
            ));

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Financial Overview", headingFont));

            document.add(new Paragraph(
                    "Total Income: " + report.getTotalIncome(), normalFont
            ));

            document.add(new Paragraph(
                    "Total Expenses: " + report.getTotalExpenses(), normalFont
            ));

            document.add(new Paragraph(
                    "Balance: " + report.getBalance(), normalFont
            ));

            document.add(new Paragraph(" "));

            if (report.getBudget() != null) {

                document.add(new Paragraph("Budget Summary", headingFont));

                document.add(new Paragraph(
                        "Budget Limit: " + report.getBudget().getLimit(), normalFont
                ));

                document.add(new Paragraph(
                        "Budget Spent: " + report.getBudget().getSpent(), normalFont
                ));

                document.add(new Paragraph(
                        "Budget Remaining: " + report.getBudget().getRemaining(), normalFont
                ));

                document.add(new Paragraph(
                        "Budget Used: " + report.getBudget().getPercentageUsed() + "%",
                        normalFont
                ));
            }

            document.add(new Paragraph(" "));

            if (report.getHighestSpendingCategory() != null) {

                document.add(new Paragraph("Spending Insights", headingFont));

                document.add(new Paragraph(
                        "Highest Spending Category: "
                                + report.getHighestSpendingCategory().getCategoryName(),
                        normalFont
                ));

                document.add(new Paragraph(
                        "Category Amount: "
                                + report.getHighestSpendingCategory().getAmount(),
                        normalFont
                ));
            }

            document.add(new Paragraph(" "));

            document.add(new Paragraph(
                    "Generated on: " + LocalDate.now(), normalFont
            ));

            document.close();

            return outputStream.toByteArray();

        } catch (DocumentException e) {
            throw new IllegalStateException("Failed to generate monthly report PDF", e);
        }
    }

}

